package com.vat.input.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vat.common.BizException;
import com.vat.common.PageResult;
import com.vat.input.entity.InputInvoice;
import com.vat.input.entity.InputTransfer;
import com.vat.input.mapper.InputInvoiceMapper;
import com.vat.input.mapper.InputTransferMapper;
import com.vat.output.service.OutputService;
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
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class InputService {

    private final InputInvoiceMapper invoiceMapper;
    private final InputTransferMapper transferMapper;
    private final TaxBureauGateway taxBureauGateway;

    public PageResult<InputInvoice> pageInvoices(long page, long size, String keyword, String category,
                                                 Integer status, String verifyStatus, String taxPeriod) {
        LambdaQueryWrapper<InputInvoice> wrapper = Wrappers.<InputInvoice>lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(InputInvoice::getInvoiceNo, keyword.trim())
                    .or().like(InputInvoice::getSupplierName, keyword.trim()));
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(InputInvoice::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(InputInvoice::getStatus, status);
        }
        if (StringUtils.hasText(verifyStatus)) {
            wrapper.eq(InputInvoice::getVerifyStatus, verifyStatus);
        }
        if (StringUtils.hasText(taxPeriod)) {
            wrapper.eq(InputInvoice::getTaxPeriod, taxPeriod);
        }
        wrapper.orderByDesc(InputInvoice::getInvoiceDate).orderByDesc(InputInvoice::getId);
        Page<InputInvoice> result = invoiceMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal());
    }

    public InputInvoice createInvoice(InputInvoice invoice) {
        if (!StringUtils.hasText(invoice.getInvoiceNo()) || !StringUtils.hasText(invoice.getSupplierName())) {
            throw new BizException("发票号码与供应商不能为空");
        }
        if (invoice.getAmount() == null || invoice.getTaxAmount() == null) {
            throw new BizException("不含税金额与税额不能为空");
        }
        long exists = invoiceMapper.selectCount(Wrappers.<InputInvoice>lambdaQuery()
                .eq(InputInvoice::getInvoiceNo, invoice.getInvoiceNo().trim())
                .eq(StringUtils.hasText(invoice.getInvoiceCode()), InputInvoice::getInvoiceCode, invoice.getInvoiceCode()));
        if (exists > 0) {
            throw new BizException("该发票已存在，请勿重复录入");
        }
        invoice.setId(null);
        invoice.setTotalAmount(invoice.getAmount().add(invoice.getTaxAmount()).setScale(2, RoundingMode.HALF_UP));
        invoice.setInvoiceDate(invoice.getInvoiceDate() == null ? LocalDate.now() : invoice.getInvoiceDate());
        invoice.setTaxPeriod(StringUtils.hasText(invoice.getTaxPeriod())
                ? invoice.getTaxPeriod() : OutputService.periodOf(invoice.getInvoiceDate()));
        invoice.setDeductibleFlag(invoice.getDeductibleFlag() == null ? 1 : invoice.getDeductibleFlag());
        invoice.setInvoiceType(StringUtils.hasText(invoice.getInvoiceType()) ? invoice.getInvoiceType() : "SPECIAL");
        invoice.setCategory(StringUtils.hasText(invoice.getCategory()) ? invoice.getCategory() : "其他");
        invoice.setTaxRate(invoice.getTaxRate() == null ? BigDecimal.ZERO : invoice.getTaxRate());
        invoice.setVerifyStatus("UNVERIFIED");
        invoice.setStatus(1);
        invoice.setSource(StringUtils.hasText(invoice.getSource()) ? invoice.getSource() : "MANUAL");
        invoiceMapper.insert(invoice);
        return invoice;
    }

    public InputInvoice verifyInvoice(Long id) {
        InputInvoice invoice = invoiceMapper.selectById(id);
        if (invoice == null) {
            throw new BizException("进项发票不存在");
        }
        TaxBureauGateway.VerifyResult result = taxBureauGateway.verifyInvoice(new TaxBureauGateway.VerifyCommand(
                invoice.getInvoiceCode(), invoice.getInvoiceNo(), invoice.getTotalAmount(),
                invoice.getInvoiceDate() == null ? null : invoice.getInvoiceDate().toString()));
        invoice.setVerifyStatus(result.success() ? "VERIFIED" : "FAILED");
        if (!result.success()) {
            invoice.setStatus(4);
        }
        invoice.setRemark(result.message());
        invoiceMapper.updateById(invoice);
        if (!result.success()) {
            throw new BizException("查验失败：" + result.message());
        }
        return invoice;
    }

    public InputInvoice certifyInvoice(Long id) {
        InputInvoice invoice = invoiceMapper.selectById(id);
        if (invoice == null) {
            throw new BizException("进项发票不存在");
        }
        if (!"VERIFIED".equals(invoice.getVerifyStatus())) {
            throw new BizException("请先完成发票查验");
        }
        if (invoice.getStatus() == null || invoice.getStatus() != 1) {
            throw new BizException("该发票当前状态不可认证");
        }
        invoice.setStatus(2);
        invoiceMapper.updateById(invoice);
        return invoice;
    }

    public PageResult<InputTransfer> pageTransfers(long page, long size, String taxPeriod, String source,
                                                   Integer status, String keyword) {
        LambdaQueryWrapper<InputTransfer> wrapper = Wrappers.<InputTransfer>lambdaQuery();
        if (StringUtils.hasText(taxPeriod)) {
            wrapper.eq(InputTransfer::getTaxPeriod, taxPeriod);
        }
        if (StringUtils.hasText(source)) {
            wrapper.eq(InputTransfer::getSource, source);
        }
        if (status != null) {
            wrapper.eq(InputTransfer::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(InputTransfer::getInvoiceNo, keyword.trim())
                    .or().like(InputTransfer::getSourceBillNo, keyword.trim())
                    .or().like(InputTransfer::getReasonName, keyword.trim()));
        }
        wrapper.orderByDesc(InputTransfer::getId);
        Page<InputTransfer> result = transferMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal());
    }

    public InputTransfer manualTransfer(InputTransfer req) {
        if (!StringUtils.hasText(req.getTaxPeriod())) {
            throw new BizException("请选择所属税期");
        }
        if (req.getTransferAmount() == null || req.getTransferAmount().signum() <= 0) {
            throw new BizException("转出税额必须大于 0");
        }
        if (!StringUtils.hasText(req.getReasonCode())) {
            throw new BizException("请选择转出原因");
        }
        InputInvoice invoice = null;
        if (req.getInputInvoiceId() != null) {
            invoice = invoiceMapper.selectById(req.getInputInvoiceId());
            if (invoice == null) {
                throw new BizException("关联的进项发票不存在");
            }
            validateInvoiceTransfer(invoice, req.getTransferAmount(), null);
            req.setInvoiceNo(invoice.getInvoiceNo());
        }
        req.setSource("MANUAL");
        req.setReasonName(reasonName(req.getReasonCode()));
        req.setStatus(2);
        req.setVersion(1);
        req.setIdempotencyKey("MANUAL-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"))
                + ThreadLocalRandom.current().nextInt(100));
        transferMapper.insert(req);
        return req;
    }

    void validateInvoiceTransfer(InputInvoice invoice, BigDecimal amount, Long excludeTransferId) {
        if (invoice.getStatus() == null || invoice.getStatus() == 4) {
            throw new BizException("发票状态异常，不允许转出");
        }
        if (!"VERIFIED".equals(invoice.getVerifyStatus()) && !"CERTIFIED".equals(invoice.getVerifyStatus())) {
            if (invoice.getStatus() != 2 && invoice.getStatus() != 3) {
                throw new BizException("发票尚未认证，不允许转出");
            }
        }
        BigDecimal already = transferMapper.selectList(Wrappers.<InputTransfer>lambdaQuery()
                        .eq(InputTransfer::getInputInvoiceId, invoice.getId())
                        .in(InputTransfer::getStatus, 2, 4)
                        .ne(excludeTransferId != null, InputTransfer::getId, excludeTransferId))
                .stream()
                .map(InputTransfer::getTransferAmount)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal available = invoice.getTaxAmount().subtract(already);
        if (amount.compareTo(available) > 0) {
            throw new BizException("转出税额超过可转出余额，剩余可转出 " + available.setScale(2, RoundingMode.HALF_UP));
        }
    }

    public static String reasonName(String code) {
        return switch (code == null ? "" : code) {
            case "EXEMPT_PROJECT" -> "免税项目用";
            case "COLLECTIVE_WELFARE" -> "集体福利";
            case "PERSONAL_CONSUMPTION" -> "个人消费";
            case "ABNORMAL_LOSS" -> "非正常损失";
            case "SIMPLE_TAX" -> "简易计税项目用";
            case "UNDIVIDED_EXEMPT" -> "免税项目无法划分";
            default -> "其他";
        };
    }

    public List<InputInvoice> certifiedForPeriod(String taxPeriod) {
        return invoiceMapper.selectList(Wrappers.<InputInvoice>lambdaQuery()
                .eq(InputInvoice::getTaxPeriod, taxPeriod)
                .in(InputInvoice::getStatus, 2, 3));
    }
}