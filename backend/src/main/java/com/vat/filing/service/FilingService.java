package com.vat.filing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vat.common.BizException;
import com.vat.common.PageResult;
import com.vat.filing.entity.TaxReturn;
import com.vat.filing.entity.TaxReturnForm;
import com.vat.filing.mapper.TaxReturnMapper;
import com.vat.input.entity.InputInvoice;
import com.vat.input.entity.InputTransfer;
import com.vat.input.mapper.InputInvoiceMapper;
import com.vat.input.mapper.InputTransferMapper;
import com.vat.master.entity.TaxOrg;
import com.vat.master.mapper.TaxOrgMapper;
import com.vat.output.entity.SalesInvoice;
import com.vat.output.mapper.SalesInvoiceMapper;
import com.vat.taxbureau.TaxBureauGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FilingService {

    private static final BigDecimal SURCHARGE_RATE = new BigDecimal("0.12");

    private final TaxReturnMapper returnMapper;
    private final SalesInvoiceMapper salesInvoiceMapper;
    private final InputInvoiceMapper inputInvoiceMapper;
    private final InputTransferMapper transferMapper;
    private final TaxOrgMapper orgMapper;
    private final TaxBureauGateway taxBureauGateway;
    private final ReturnEngineService returnEngineService;

    public PageResult<TaxReturn> page(long page, long size, String taxPeriod, Integer status) {
        LambdaQueryWrapper<TaxReturn> wrapper = Wrappers.<TaxReturn>lambdaQuery();
        if (StringUtils.hasText(taxPeriod)) {
            wrapper.eq(TaxReturn::getTaxPeriod, taxPeriod);
        }
        if (status != null) {
            wrapper.eq(TaxReturn::getStatus, status);
        }
        wrapper.orderByDesc(TaxReturn::getTaxPeriod).orderByDesc(TaxReturn::getId);
        Page<TaxReturn> result = returnMapper.selectPage(new Page<>(page, size), wrapper);
        Map<Long, TaxOrg> orgs = orgMapper.selectList(null).stream()
                .collect(Collectors.toMap(TaxOrg::getId, Function.identity()));
        result.getRecords().forEach(r -> {
            TaxOrg org = orgs.get(r.getOrgId());
            if (org != null) {
                r.setOrgName(org.getName());
            }
        });
        return PageResult.of(result.getRecords(), result.getTotal());
    }

    @Transactional
    public TaxReturn generate(String taxPeriod, Long orgId) {
        if (!StringUtils.hasText(taxPeriod)) {
            throw new BizException("请选择所属税期");
        }
        Long targetOrg = orgId == null ? 1L : orgId;
        TaxReturn exist = returnMapper.selectOne(Wrappers.<TaxReturn>lambdaQuery()
                .eq(TaxReturn::getTaxPeriod, taxPeriod)
                .eq(TaxReturn::getOrgId, targetOrg)
                .last("limit 1"));
        if (exist != null && (exist.getStatus() == 3 || exist.getStatus() == 4)) {
            throw new BizException("该税期已申报或已缴款，不能重新生成");
        }

        BigDecimal outputTax = sumSalesTax(taxPeriod);
        BigDecimal inputTax = sumInputTax(taxPeriod);
        BigDecimal transferOut = sumTransfer(taxPeriod);
        BigDecimal openingCredit = previousCredit(taxPeriod, targetOrg);
        BigDecimal deductibleInput = inputTax.subtract(transferOut).max(BigDecimal.ZERO);
        BigDecimal payable = outputTax.subtract(deductibleInput).subtract(openingCredit);
        BigDecimal creditForward = BigDecimal.ZERO;
        if (payable.signum() < 0) {
            creditForward = payable.abs();
            payable = BigDecimal.ZERO;
        }
        payable = payable.setScale(2, RoundingMode.HALF_UP);
        BigDecimal surcharge = payable.multiply(SURCHARGE_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalPayable = payable.add(surcharge);

        TaxReturn ret = exist == null ? new TaxReturn() : exist;
        ret.setTaxPeriod(taxPeriod);
        ret.setOrgId(targetOrg);
        ret.setOutputTax(outputTax);
        ret.setInputTax(inputTax);
        ret.setTransferOut(transferOut);
        ret.setOpeningCredit(openingCredit);
        ret.setDeductibleInput(deductibleInput.setScale(2, RoundingMode.HALF_UP));
        ret.setPayableTax(payable);
        ret.setSurcharge(surcharge);
        ret.setTotalPayable(totalPayable.setScale(2, RoundingMode.HALF_UP));
        ret.setCreditForward(creditForward.setScale(2, RoundingMode.HALF_UP));
        ret.setStatus(2);
        ret.setTaxBureauNo(null);
        ret.setSubmittedAt(null);
        ret.setPaidAt(null);
        ret.setVoucherNo(null);
        ret.setRemark("按当期发票与转出台账自动生成");
        if (ret.getId() == null) {
            returnMapper.insert(ret);
        } else {
            returnMapper.updateById(ret);
        }

        transferMapper.update(null, Wrappers.<InputTransfer>lambdaUpdate()
                .eq(InputTransfer::getTaxPeriod, taxPeriod)
                .eq(InputTransfer::getStatus, 2)
                .set(InputTransfer::getStatus, 4));
        returnEngineService.generateForms(ret);
        return ret;
    }

    public List<TaxReturnForm> forms(Long id) {
        TaxReturn ret = require(id);
        List<TaxReturnForm> forms = returnEngineService.forms(id);
        if (forms.isEmpty()) {
            forms = returnEngineService.generateForms(ret);
        }
        return forms;
    }

    public List<Map<String, Object>> validateForms(Long id) {
        TaxReturn ret = require(id);
        if (returnEngineService.forms(id).isEmpty()) {
            returnEngineService.generateForms(ret);
        }
        return returnEngineService.validate(id);
    }

    public List<Map<String, Object>> templates() {
        return returnEngineService.templates();
    }

    public TaxReturn submit(Long id) {
        TaxReturn ret = require(id);
        if (ret.getStatus() == null || (ret.getStatus() != 2 && ret.getStatus() != 5)) {
            throw new BizException("仅已生成的申报表可以提交");
        }
        TaxBureauGateway.SubmitResult result = taxBureauGateway.submitReturn(new TaxBureauGateway.SubmitCommand(
                ret.getId(), ret.getTaxPeriod(), ret.getPayableTax(), ret.getTotalPayable()));
        if (!result.success()) {
            ret.setStatus(5);
            ret.setRemark(result.message());
            returnMapper.updateById(ret);
            throw new BizException("申报失败：" + result.message());
        }
        ret.setStatus(3);
        ret.setTaxBureauNo(result.taxBureauNo());
        ret.setSubmittedAt(LocalDateTime.now());
        ret.setRemark(result.message());
        returnMapper.updateById(ret);
        return ret;
    }

    public TaxReturn pay(Long id) {
        TaxReturn ret = require(id);
        if (ret.getStatus() == null || ret.getStatus() != 3) {
            throw new BizException("请先完成申报，再发起缴款");
        }
        TaxBureauGateway.PayResult result = taxBureauGateway.pay(new TaxBureauGateway.PayCommand(
                ret.getId(), ret.getTaxPeriod(), ret.getTotalPayable()));
        if (!result.success()) {
            ret.setRemark(result.message());
            returnMapper.updateById(ret);
            throw new BizException("缴款失败：" + result.message());
        }
        ret.setStatus(4);
        ret.setVoucherNo(result.voucherNo());
        ret.setPaidAt(LocalDateTime.now());
        ret.setRemark(result.message());
        returnMapper.updateById(ret);
        return ret;
    }

    public TaxReturn detail(Long id) {
        return require(id);
    }

    public Map<String, Object> reconciliation(String taxPeriod) {
        if (!StringUtils.hasText(taxPeriod)) {
            throw new BizException("请选择所属税期");
        }
        BigDecimal outputTax = sumSalesTax(taxPeriod);
        BigDecimal inputTax = sumInputTax(taxPeriod);
        BigDecimal transferOut = sumTransfer(taxPeriod);
        BigDecimal feeTransfer = sumTransferBySource(taxPeriod, "FEE_CONTROL");
        BigDecimal paymentTransfer = sumTransferBySource(taxPeriod, "PAYMENT");
        BigDecimal manualTransfer = sumTransferBySource(taxPeriod, "MANUAL");
        TaxReturn ret = returnMapper.selectOne(Wrappers.<TaxReturn>lambdaQuery()
                .eq(TaxReturn::getTaxPeriod, taxPeriod)
                .eq(TaxReturn::getOrgId, 1L)
                .last("limit 1"));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("taxPeriod", taxPeriod);
        data.put("outputTax", outputTax);
        data.put("inputTax", inputTax);
        data.put("transferOut", transferOut);
        data.put("feeTransfer", feeTransfer);
        data.put("paymentTransfer", paymentTransfer);
        data.put("manualTransfer", manualTransfer);
        data.put("returnPayable", ret == null ? BigDecimal.ZERO : ret.getPayableTax());
        data.put("returnTransferOut", ret == null ? BigDecimal.ZERO : ret.getTransferOut());

        List<Map<String, Object>> checks = new java.util.ArrayList<>();
        checks.add(check("销项税额", outputTax, ret == null ? null : ret.getOutputTax()));
        checks.add(check("进项税额", inputTax, ret == null ? null : ret.getInputTax()));
        checks.add(check("进项转出", transferOut, ret == null ? null : ret.getTransferOut()));
        checks.add(check("转出分源合计", transferOut, feeTransfer.add(paymentTransfer).add(manualTransfer)));
        data.put("checks", checks);
        data.put("status", checks.stream().allMatch(c -> "OK".equals(c.get("status"))) ? "OK" : "DIFF");
        return data;
    }

    private Map<String, Object> check(String name, BigDecimal expected, BigDecimal actual) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", name);
        item.put("expected", expected);
        item.put("actual", actual);
        if (actual == null) {
            item.put("diff", null);
            item.put("status", "PENDING");
        } else {
            BigDecimal diff = expected.subtract(actual);
            item.put("diff", diff);
            item.put("status", diff.abs().compareTo(new BigDecimal("0.01")) <= 0 ? "OK" : "DIFF");
        }
        return item;
    }

    private TaxReturn require(Long id) {
        TaxReturn ret = returnMapper.selectById(id);
        if (ret == null) {
            throw new BizException("申报表不存在");
        }
        return ret;
    }

    private BigDecimal sumSalesTax(String period) {
        return salesInvoiceMapper.selectList(Wrappers.<SalesInvoice>lambdaQuery()
                        .eq(SalesInvoice::getTaxPeriod, period)
                        .in(SalesInvoice::getStatus, 2, 3))
                .stream()
                .map(SalesInvoice::getTaxAmount)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal sumInputTax(String period) {
        return inputInvoiceMapper.selectList(Wrappers.<InputInvoice>lambdaQuery()
                        .eq(InputInvoice::getTaxPeriod, period)
                        .in(InputInvoice::getStatus, 2, 3))
                .stream()
                .map(InputInvoice::getTaxAmount)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal sumTransfer(String period) {
        return transferMapper.selectList(Wrappers.<InputTransfer>lambdaQuery()
                        .eq(InputTransfer::getTaxPeriod, period)
                        .in(InputTransfer::getStatus, 2, 4))
                .stream()
                .map(InputTransfer::getTransferAmount)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal sumTransferBySource(String period, String source) {
        return transferMapper.selectList(Wrappers.<InputTransfer>lambdaQuery()
                        .eq(InputTransfer::getTaxPeriod, period)
                        .eq(InputTransfer::getSource, source)
                        .in(InputTransfer::getStatus, 2, 4))
                .stream()
                .map(InputTransfer::getTransferAmount)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal previousCredit(String period, Long orgId) {
        TaxReturn previous = returnMapper.selectOne(Wrappers.<TaxReturn>lambdaQuery()
                .lt(TaxReturn::getTaxPeriod, period)
                .eq(TaxReturn::getOrgId, orgId)
                .in(TaxReturn::getStatus, 3, 4)
                .orderByDesc(TaxReturn::getTaxPeriod)
                .last("limit 1"));
        return previous == null || previous.getCreditForward() == null ? BigDecimal.ZERO : previous.getCreditForward();
    }
}