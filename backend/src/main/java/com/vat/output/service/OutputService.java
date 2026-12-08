package com.vat.output.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vat.common.BizException;
import com.vat.common.PageResult;
import com.vat.master.entity.TaxOrg;
import com.vat.master.mapper.TaxOrgMapper;
import com.vat.output.entity.Policy;
import com.vat.output.entity.SalesInvoice;
import com.vat.output.mapper.PolicyMapper;
import com.vat.output.mapper.SalesInvoiceMapper;
import com.vat.taxbureau.TaxBureauGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OutputService {

    private static final BigDecimal DEFAULT_RATE = new BigDecimal("0.06");

    private final PolicyMapper policyMapper;
    private final SalesInvoiceMapper invoiceMapper;
    private final TaxOrgMapper orgMapper;
    private final TaxBureauGateway taxBureauGateway;

    public PageResult<Policy> pagePolicies(long page, long size, String keyword, Integer status, String taxPeriod) {
        LambdaQueryWrapper<Policy> wrapper = Wrappers.<Policy>lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Policy::getPolicyNo, keyword.trim())
                    .or().like(Policy::getHolderName, keyword.trim())
                    .or().like(Policy::getProductName, keyword.trim()));
        }
        if (status != null) {
            wrapper.eq(Policy::getStatus, status);
        }
        if (StringUtils.hasText(taxPeriod)) {
            wrapper.eq(Policy::getTaxPeriod, taxPeriod);
        }
        wrapper.orderByDesc(Policy::getIssueDate).orderByDesc(Policy::getId);
        Page<Policy> result = policyMapper.selectPage(new Page<>(page, size), wrapper);
        fillOrg(result.getRecords());
        return PageResult.of(result.getRecords(), result.getTotal());
    }

    public Policy createPolicy(Policy policy) {
        if (!StringUtils.hasText(policy.getHolderName()) || !StringUtils.hasText(policy.getProductName())) {
            throw new BizException("投保人与险种名称不能为空");
        }
        if (policy.getPremiumAmount() == null || policy.getPremiumAmount().signum() <= 0) {
            throw new BizException("保费金额必须大于 0");
        }
        if (policy.getOrgId() == null) {
            policy.setOrgId(1L);
        }
        if (!StringUtils.hasText(policy.getInsuranceType())) {
            policy.setInsuranceType("其他");
        }
        boolean exempt = policy.getExemptFlag() != null && policy.getExemptFlag() == 1;
        BigDecimal rate = exempt ? BigDecimal.ZERO : (policy.getTaxRate() == null ? DEFAULT_RATE : policy.getTaxRate());
        BigDecimal premium = policy.getPremiumAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal net;
        BigDecimal tax;
        if (exempt || rate.signum() == 0) {
            net = premium;
            tax = BigDecimal.ZERO;
        } else {
            net = premium.divide(BigDecimal.ONE.add(rate), 2, RoundingMode.HALF_UP);
            tax = premium.subtract(net);
        }
        if (!StringUtils.hasText(policy.getPolicyNo())) {
            policy.setPolicyNo("P" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                    + String.format("%02d", ThreadLocalRandom.current().nextInt(100)));
        }
        policy.setId(null);
        policy.setPremiumAmount(premium);
        policy.setNetAmount(net);
        policy.setTaxRate(rate);
        policy.setTaxAmount(tax);
        policy.setExemptFlag(exempt ? 1 : 0);
        policy.setIssueDate(policy.getIssueDate() == null ? LocalDate.now() : policy.getIssueDate());
        policy.setTaxPeriod(StringUtils.hasText(policy.getTaxPeriod())
                ? policy.getTaxPeriod() : periodOf(policy.getIssueDate()));
        policy.setStatus(1);
        policyMapper.insert(policy);
        return policy;
    }

    public SalesInvoice issueInvoice(Long policyId) {
        Policy policy = policyMapper.selectById(policyId);
        if (policy == null) {
            throw new BizException("保单不存在");
        }
        if (policy.getStatus() != null && policy.getStatus() != 1) {
            throw new BizException("该保单当前状态不可开票");
        }
        boolean exempt = policy.getExemptFlag() != null && policy.getExemptFlag() == 1;
        SalesInvoice invoice = new SalesInvoice();
        invoice.setInvoiceNo("INV" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%02d", ThreadLocalRandom.current().nextInt(100)));
        invoice.setInvoiceCode("031001");
        invoice.setPolicyId(policy.getId());
        invoice.setOrgId(policy.getOrgId());
        invoice.setBuyerName(policy.getHolderName());
        invoice.setInvoiceType(exempt ? "EXEMPT" : "BLUE");
        invoice.setAmount(policy.getNetAmount());
        invoice.setTaxRate(policy.getTaxRate());
        invoice.setTaxAmount(policy.getTaxAmount());
        invoice.setTotalAmount(policy.getPremiumAmount());
        invoice.setTaxPeriod(policy.getTaxPeriod());
        invoice.setStatus(1);
        invoiceMapper.insert(invoice);

        TaxBureauGateway.InvoiceResult result = taxBureauGateway.issueInvoice(new TaxBureauGateway.InvoiceCommand(
                invoice.getId(), invoice.getInvoiceNo(), invoice.getInvoiceCode(), invoice.getBuyerName(),
                invoice.getAmount(), invoice.getTaxRate(), invoice.getTaxAmount(), invoice.getTotalAmount(),
                invoice.getInvoiceType(), invoice.getTaxPeriod(), invoice.getOrgId()));
        if (!result.success()) {
            invoice.setStatus(4);
            invoice.setRemark(result.message());
            invoiceMapper.updateById(invoice);
            throw new BizException("开票失败：" + result.message());
        }
        invoice.setStatus(2);
        invoice.setTaxBureauSerial(result.serial());
        invoice.setIssuedAt(LocalDateTime.now());
        invoiceMapper.updateById(invoice);

        Policy update = new Policy();
        update.setId(policy.getId());
        update.setStatus(2);
        policyMapper.updateById(update);
        return invoice;
    }

    public SalesInvoice redInvoice(Long originalInvoiceId, String reason) {
        SalesInvoice original = invoiceMapper.selectById(originalInvoiceId);
        if (original == null || original.getStatus() == null || original.getStatus() != 2) {
            throw new BizException("仅已开具的蓝票可以红冲");
        }
        if ("RED".equals(original.getInvoiceType())) {
            throw new BizException("红字发票不能再次红冲");
        }
        if (!StringUtils.hasText(reason)) {
            throw new BizException("请填写红冲原因");
        }
        long exists = invoiceMapper.selectCount(Wrappers.<SalesInvoice>lambdaQuery()
                .eq(SalesInvoice::getOriginalInvoiceId, originalInvoiceId)
                .in(SalesInvoice::getStatus, 1, 2));
        if (exists > 0) {
            throw new BizException("该发票已存在红字发票");
        }
        SalesInvoice red = new SalesInvoice();
        red.setInvoiceNo("RED" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%02d", ThreadLocalRandom.current().nextInt(100)));
        red.setInvoiceCode(original.getInvoiceCode());
        red.setPolicyId(original.getPolicyId());
        red.setOrgId(original.getOrgId());
        red.setBuyerName(original.getBuyerName());
        red.setInvoiceType("RED");
        red.setAmount(original.getAmount().negate());
        red.setTaxRate(original.getTaxRate());
        red.setTaxAmount(original.getTaxAmount().negate());
        red.setTotalAmount(original.getTotalAmount().negate());
        red.setTaxPeriod(original.getTaxPeriod());
        red.setStatus(1);
        red.setOriginalInvoiceId(original.getId());
        red.setRedReason(reason);
        invoiceMapper.insert(red);

        TaxBureauGateway.InvoiceResult result = taxBureauGateway.issueInvoice(new TaxBureauGateway.InvoiceCommand(
                red.getId(), red.getInvoiceNo(), red.getInvoiceCode(), red.getBuyerName(),
                red.getAmount(), red.getTaxRate(), red.getTaxAmount(), red.getTotalAmount(),
                red.getInvoiceType(), red.getTaxPeriod(), red.getOrgId()));
        if (!result.success()) {
            red.setStatus(4);
            red.setRemark(result.message());
            invoiceMapper.updateById(red);
            throw new BizException("红冲失败：" + result.message());
        }
        red.setStatus(2);
        red.setTaxBureauSerial(result.serial());
        red.setIssuedAt(LocalDateTime.now());
        invoiceMapper.updateById(red);

        SalesInvoice updateOriginal = new SalesInvoice();
        updateOriginal.setId(original.getId());
        updateOriginal.setStatus(3);
        invoiceMapper.updateById(updateOriginal);

        if (original.getPolicyId() != null) {
            Policy policy = new Policy();
            policy.setId(original.getPolicyId());
            policy.setStatus(3);
            policyMapper.updateById(policy);
        }
        return red;
    }

    public PageResult<SalesInvoice> pageInvoices(long page, long size, String keyword, String invoiceType,
                                                  String taxPeriod, Integer status) {
        LambdaQueryWrapper<SalesInvoice> wrapper = Wrappers.<SalesInvoice>lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SalesInvoice::getInvoiceNo, keyword.trim())
                    .or().like(SalesInvoice::getBuyerName, keyword.trim()));
        }
        if (StringUtils.hasText(invoiceType)) {
            wrapper.eq(SalesInvoice::getInvoiceType, invoiceType);
        }
        if (StringUtils.hasText(taxPeriod)) {
            wrapper.eq(SalesInvoice::getTaxPeriod, taxPeriod);
        }
        if (status != null) {
            wrapper.eq(SalesInvoice::getStatus, status);
        }
        wrapper.orderByDesc(SalesInvoice::getId);
        Page<SalesInvoice> result = invoiceMapper.selectPage(new Page<>(page, size), wrapper);
        fillInvoiceRefs(result.getRecords());
        return PageResult.of(result.getRecords(), result.getTotal());
    }

    private void fillOrg(List<Policy> policies) {
        Map<Long, TaxOrg> orgs = orgMapper.selectList(null).stream()
                .collect(Collectors.toMap(TaxOrg::getId, Function.identity()));
        policies.forEach(p -> {
            TaxOrg org = orgs.get(p.getOrgId());
            if (org != null) {
                p.setOrgName(org.getName());
            }
        });
    }

    private void fillInvoiceRefs(List<SalesInvoice> invoices) {
        Map<Long, TaxOrg> orgs = orgMapper.selectList(null).stream()
                .collect(Collectors.toMap(TaxOrg::getId, Function.identity()));
        Map<Long, Policy> policies = policyMapper.selectList(null).stream()
                .collect(Collectors.toMap(Policy::getId, Function.identity()));
        invoices.forEach(inv -> {
            TaxOrg org = orgs.get(inv.getOrgId());
            if (org != null) {
                inv.setOrgName(org.getName());
            }
            Policy policy = policies.get(inv.getPolicyId());
            if (policy != null) {
                inv.setPolicyNo(policy.getPolicyNo());
            }
        });
    }

    public static String periodOf(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM"));
    }
}