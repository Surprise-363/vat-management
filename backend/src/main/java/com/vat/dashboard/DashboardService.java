package com.vat.dashboard;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vat.filing.entity.TaxReturn;
import com.vat.filing.mapper.TaxReturnMapper;
import com.vat.input.entity.InputInvoice;
import com.vat.input.entity.InputTransfer;
import com.vat.input.entity.IntegrationLog;
import com.vat.input.mapper.InputInvoiceMapper;
import com.vat.input.mapper.InputTransferMapper;
import com.vat.input.mapper.IntegrationLogMapper;
import com.vat.output.entity.Policy;
import com.vat.output.entity.SalesInvoice;
import com.vat.output.mapper.PolicyMapper;
import com.vat.output.mapper.SalesInvoiceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PolicyMapper policyMapper;
    private final SalesInvoiceMapper salesInvoiceMapper;
    private final InputInvoiceMapper inputInvoiceMapper;
    private final InputTransferMapper transferMapper;
    private final TaxReturnMapper returnMapper;
    private final IntegrationLogMapper logMapper;

    public Map<String, Object> overview(String taxPeriod) {
        String period = StringUtils.hasText(taxPeriod) ? taxPeriod : YearMonth.now().toString();
        Map<String, Object> data = new LinkedHashMap<>();

        BigDecimal outputTax = sumSalesTax(period);
        BigDecimal inputTax = sumInputTax(period);
        BigDecimal transferOut = sumTransfer(period);
        TaxReturn currentReturn = returnMapper.selectOne(Wrappers.<TaxReturn>lambdaQuery()
                .eq(TaxReturn::getTaxPeriod, period).eq(TaxReturn::getOrgId, 1L).last("limit 1"));
        BigDecimal payable = currentReturn == null
                ? outputTax.subtract(inputTax.subtract(transferOut).max(BigDecimal.ZERO))
                    .subtract(previousCredit(period)).max(BigDecimal.ZERO)
                : currentReturn.getPayableTax();

        Map<String, Object> kpi = new LinkedHashMap<>();
        kpi.put("taxPeriod", period);
        kpi.put("outputTax", outputTax);
        kpi.put("inputTax", inputTax);
        kpi.put("transferOut", transferOut);
        kpi.put("payableTax", payable);
        kpi.put("pendingPolicies", policyMapper.selectCount(Wrappers.<Policy>lambdaQuery().eq(Policy::getStatus, 1)));
        kpi.put("pendingInputs", inputInvoiceMapper.selectCount(Wrappers.<InputInvoice>lambdaQuery().eq(InputInvoice::getStatus, 1)));
        kpi.put("abnormalInputs", inputInvoiceMapper.selectCount(Wrappers.<InputInvoice>lambdaQuery().eq(InputInvoice::getStatus, 4)));
        kpi.put("pendingReturns", returnMapper.selectCount(Wrappers.<TaxReturn>lambdaQuery().in(TaxReturn::getStatus, 2, 3)));
        kpi.put("invoiceTotal", salesInvoiceMapper.selectCount(Wrappers.<SalesInvoice>lambdaQuery().in(SalesInvoice::getStatus, 2, 3)));
        kpi.put("returnStatus", currentReturn == null ? 1 : currentReturn.getStatus());
        data.put("kpi", kpi);

        data.put("trend", trend(period, 6));
        data.put("transferSource", transferSource(period));
        data.put("inputCategory", inputCategory(period));
        data.put("invoiceStatus", invoiceStatus(period));
        data.put("recentLogs", logMapper.selectList(Wrappers.<IntegrationLog>lambdaQuery()
                .orderByDesc(IntegrationLog::getId).last("limit 8")));
        return data;
    }

    private List<Map<String, Object>> trend(String period, int months) {
        List<Map<String, Object>> rows = new ArrayList<>();
        YearMonth end = YearMonth.parse(period);
        for (int i = months - 1; i >= 0; i--) {
            String p = end.minusMonths(i).toString();
            BigDecimal output = sumSalesTax(p);
            BigDecimal input = sumInputTax(p);
            BigDecimal transfer = sumTransfer(p);
            TaxReturn ret = returnMapper.selectOne(Wrappers.<TaxReturn>lambdaQuery()
                    .eq(TaxReturn::getTaxPeriod, p).eq(TaxReturn::getOrgId, 1L).last("limit 1"));
            BigDecimal payable = ret == null
                    ? output.subtract(input.subtract(transfer).max(BigDecimal.ZERO))
                        .subtract(previousCredit(p)).max(BigDecimal.ZERO)
                    : ret.getPayableTax();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("period", p);
            row.put("outputTax", output);
            row.put("inputTax", input);
            row.put("transferOut", transfer);
            row.put("payableTax", payable);
            rows.add(row);
        }
        return rows;
    }

    private List<Map<String, Object>> transferSource(String period) {
        List<InputTransfer> transfers = transferMapper.selectList(Wrappers.<InputTransfer>lambdaQuery()
                .eq(InputTransfer::getTaxPeriod, period).in(InputTransfer::getStatus, 2, 4));
        Map<String, BigDecimal> grouped = new LinkedHashMap<>();
        grouped.put("FEE_CONTROL", BigDecimal.ZERO);
        grouped.put("PAYMENT", BigDecimal.ZERO);
        grouped.put("MANUAL", BigDecimal.ZERO);
        transfers.forEach(t -> grouped.merge(t.getSource(), nvl(t.getTransferAmount()), BigDecimal::add));
        List<Map<String, Object>> rows = new ArrayList<>();
        grouped.forEach((k, v) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("source", k);
            row.put("name", switch (k) {
                case "FEE_CONTROL" -> "费控系统";
                case "PAYMENT" -> "收付费系统";
                default -> "手工调整";
            });
            row.put("amount", v.setScale(2, RoundingMode.HALF_UP));
            rows.add(row);
        });
        return rows;
    }

    private List<Map<String, Object>> inputCategory(String period) {
        List<InputInvoice> invoices = inputInvoiceMapper.selectList(Wrappers.<InputInvoice>lambdaQuery()
                .eq(InputInvoice::getTaxPeriod, period).in(InputInvoice::getStatus, 2, 3));
        Map<String, BigDecimal> grouped = new LinkedHashMap<>();
        invoices.forEach(i -> grouped.merge(i.getCategory() == null ? "其他" : i.getCategory(),
                nvl(i.getTaxAmount()), BigDecimal::add));
        List<Map<String, Object>> rows = new ArrayList<>();
        grouped.forEach((k, v) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("category", k);
            row.put("amount", v.setScale(2, RoundingMode.HALF_UP));
            rows.add(row);
        });
        return rows;
    }

    private List<Map<String, Object>> invoiceStatus(String period) {
        List<SalesInvoice> invoices = salesInvoiceMapper.selectList(Wrappers.<SalesInvoice>lambdaQuery()
                .eq(SalesInvoice::getTaxPeriod, period));
        long issued = invoices.stream().filter(i -> i.getStatus() != null && i.getStatus() == 2).count();
        long red = invoices.stream().filter(i -> "RED".equals(i.getInvoiceType())).count();
        long failed = invoices.stream().filter(i -> i.getStatus() != null && i.getStatus() == 4).count();
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(Map.of("name", "已开具", "value", issued));
        rows.add(Map.of("name", "红字发票", "value", red));
        rows.add(Map.of("name", "开票失败", "value", failed));
        return rows;
    }

    private BigDecimal sumSalesTax(String period) {
        return salesInvoiceMapper.selectList(Wrappers.<SalesInvoice>lambdaQuery()
                        .eq(SalesInvoice::getTaxPeriod, period).in(SalesInvoice::getStatus, 2, 3))
                .stream().map(SalesInvoice::getTaxAmount).filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal sumInputTax(String period) {
        return inputInvoiceMapper.selectList(Wrappers.<InputInvoice>lambdaQuery()
                        .eq(InputInvoice::getTaxPeriod, period).in(InputInvoice::getStatus, 2, 3))
                .stream().map(InputInvoice::getTaxAmount).filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal sumTransfer(String period) {
        return transferMapper.selectList(Wrappers.<InputTransfer>lambdaQuery()
                        .eq(InputTransfer::getTaxPeriod, period).in(InputTransfer::getStatus, 2, 4))
                .stream().map(InputTransfer::getTransferAmount).filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal previousCredit(String period) {
        TaxReturn previous = returnMapper.selectOne(Wrappers.<TaxReturn>lambdaQuery()
                .lt(TaxReturn::getTaxPeriod, period)
                .eq(TaxReturn::getOrgId, 1L)
                .in(TaxReturn::getStatus, 3, 4)
                .orderByDesc(TaxReturn::getTaxPeriod)
                .last("limit 1"));
        return previous == null || previous.getCreditForward() == null ? BigDecimal.ZERO : previous.getCreditForward();
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}