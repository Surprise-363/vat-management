package com.vat.filing.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vat.filing.entity.TaxFormLine;
import com.vat.filing.entity.TaxFormTemplate;
import com.vat.filing.entity.TaxReturn;
import com.vat.filing.entity.TaxReturnForm;
import com.vat.filing.entity.TaxReturnFormLine;
import com.vat.filing.mapper.TaxFormLineMapper;
import com.vat.filing.mapper.TaxFormTemplateMapper;
import com.vat.filing.mapper.TaxReturnFormLineMapper;
import com.vat.filing.mapper.TaxReturnFormMapper;
import com.vat.input.entity.InputInvoice;
import com.vat.input.entity.InputTransfer;
import com.vat.input.mapper.InputInvoiceMapper;
import com.vat.input.mapper.InputTransferMapper;
import com.vat.output.entity.Policy;
import com.vat.output.entity.SalesInvoice;
import com.vat.output.mapper.PolicyMapper;
import com.vat.output.mapper.SalesInvoiceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReturnEngineService {

    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private final TaxFormTemplateMapper templateMapper;
    private final TaxFormLineMapper templateLineMapper;
    private final TaxReturnFormMapper formMapper;
    private final TaxReturnFormLineMapper formLineMapper;
    private final SalesInvoiceMapper salesInvoiceMapper;
    private final InputInvoiceMapper inputInvoiceMapper;
    private final InputTransferMapper transferMapper;
    private final PolicyMapper policyMapper;
    private final ObjectMapper objectMapper;

    public List<TaxReturnForm> generateForms(TaxReturn ret) {
        String period = ret.getTaxPeriod();
        if (!StringUtils.hasText(period)) {
            throw new IllegalArgumentException("申报表缺少所属税期");
        }
        List<TaxReturnForm> existing = formMapper.selectList(Wrappers.<TaxReturnForm>lambdaQuery()
                .eq(TaxReturnForm::getReturnId, ret.getId()));
        for (TaxReturnForm form : existing) {
            formLineMapper.delete(Wrappers.<TaxReturnFormLine>lambdaQuery()
                    .eq(TaxReturnFormLine::getFormId, form.getId()));
        }
        formMapper.delete(Wrappers.<TaxReturnForm>lambdaQuery().eq(TaxReturnForm::getReturnId, ret.getId()));

        YearMonth ym = YearMonth.parse(period);
        LocalDate periodStart = ym.atDay(1);
        LocalDate periodEnd = ym.atEndOfMonth();
        List<TaxFormTemplate> templates = templateMapper.selectList(Wrappers.<TaxFormTemplate>lambdaQuery()
                .eq(TaxFormTemplate::getStatus, 1)
                .le(TaxFormTemplate::getEffectiveFrom, periodEnd)
                .and(w -> w.isNull(TaxFormTemplate::getEffectiveTo)
                        .or().ge(TaxFormTemplate::getEffectiveTo, periodStart))
                .orderByAsc(TaxFormTemplate::getId));
        if (templates.isEmpty()) {
            throw new IllegalArgumentException("未找到适用税期的申报表模板");
        }

        Map<String, BigDecimal> data = buildData(ret, period);
        List<TaxReturnForm> forms = new ArrayList<>();
        for (TaxFormTemplate template : templates) {
            List<TaxFormLine> lines = templateLineMapper.selectList(Wrappers.<TaxFormLine>lambdaQuery()
                    .eq(TaxFormLine::getTemplateId, template.getId())
                    .orderByAsc(TaxFormLine::getSortNo));
            TaxReturnForm form = new TaxReturnForm();
            form.setReturnId(ret.getId());
            form.setTemplateId(template.getId());
            form.setFormCode(template.getFormCode());
            form.setFormName(template.getFormName());
            form.setFormType(template.getFormType());
            form.setVersion(template.getVersion());
            form.setStatus("GENERATED");
            form.setGeneratedAt(LocalDateTime.now());
            formMapper.insert(form);

            List<TaxReturnFormLine> formLines = new ArrayList<>();
            Map<String, BigDecimal> lineData = new LinkedHashMap<>();
            for (TaxFormLine line : lines) {
                BigDecimal amount = data.getOrDefault(line.getDataSource(), ZERO).setScale(2, RoundingMode.HALF_UP);
                TaxReturnFormLine formLine = new TaxReturnFormLine();
                formLine.setFormId(form.getId());
                formLine.setLineCode(line.getLineCode());
                formLine.setLineName(line.getLineName());
                formLine.setSortNo(line.getSortNo());
                formLine.setAmount(amount);
                formLine.setDataSource(line.getDataSource());
                formLine.setRemark(line.getRemark());
                formLineMapper.insert(formLine);
                formLines.add(formLine);
                lineData.put(line.getLineCode(), amount);
            }
            form.setLines(formLines);
            form.setDataJson(toJson(lineData));
            formMapper.updateById(form);
            forms.add(form);
        }
        return forms;
    }

    public List<TaxReturnForm> forms(Long returnId) {
        List<TaxReturnForm> forms = formMapper.selectList(Wrappers.<TaxReturnForm>lambdaQuery()
                .eq(TaxReturnForm::getReturnId, returnId)
                .orderByAsc(TaxReturnForm::getId));
        for (TaxReturnForm form : forms) {
            form.setLines(formLineMapper.selectList(Wrappers.<TaxReturnFormLine>lambdaQuery()
                    .eq(TaxReturnFormLine::getFormId, form.getId())
                    .orderByAsc(TaxReturnFormLine::getSortNo)));
        }
        return forms;
    }

    public List<Map<String, Object>> templates() {
        List<TaxFormTemplate> templates = templateMapper.selectList(Wrappers.<TaxFormTemplate>lambdaQuery()
                .orderByAsc(TaxFormTemplate::getId));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (TaxFormTemplate template : templates) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("template", template);
            row.put("lines", templateLineMapper.selectList(Wrappers.<TaxFormLine>lambdaQuery()
                    .eq(TaxFormLine::getTemplateId, template.getId())
                    .orderByAsc(TaxFormLine::getSortNo)));
            rows.add(row);
        }
        return rows;
    }

    public List<Map<String, Object>> validate(Long returnId) {
        Map<String, Map<String, BigDecimal>> forms = new HashMap<>();
        for (TaxReturnForm form : forms(returnId)) {
            forms.put(form.getFormCode(), form.getLines().stream()
                    .collect(Collectors.toMap(TaxReturnFormLine::getLineCode,
                            l -> l.getAmount() == null ? ZERO : l.getAmount(), (a, b) -> a)));
        }
        Map<String, BigDecimal> main = forms.getOrDefault("VAT_MAIN_2026", Map.of());
        Map<String, BigDecimal> s1 = forms.getOrDefault("VAT_S1_2026", Map.of());
        Map<String, BigDecimal> s2 = forms.getOrDefault("VAT_S2_2026", Map.of());
        Map<String, BigDecimal> surtax = forms.getOrDefault("VAT_SURTAX_2026", Map.of());

        List<Map<String, Object>> checks = new ArrayList<>();
        checks.add(check("主表销项 = 附表一销项合计", val(main, "M02"), val(s1, "S1_07")));
        checks.add(check("主表进项 = 附表二进项合计", val(main, "M03"), val(s2, "S2_04")));
        checks.add(check("主表转出 = 附表二转出合计", val(main, "M04"), val(s2, "S2_10")));
        BigDecimal expectedPayable = val(main, "M02")
                .subtract(val(main, "M03").subtract(val(main, "M04")).max(BigDecimal.ZERO))
                .subtract(val(main, "M05")).max(BigDecimal.ZERO);
        checks.add(check("主表应纳税额公式", expectedPayable, val(main, "M07")));
        checks.add(check("主表附加税费 = 附加税费合计", val(main, "M08"), val(surtax, "T05")));
        checks.add(check("主表应缴合计 = 应纳税额 + 附加税费",
                val(main, "M07").add(val(main, "M08")), val(main, "M09")));
        BigDecimal transferSum = val(s2, "S2_05").add(val(s2, "S2_06")).add(val(s2, "S2_07"))
                .add(val(s2, "S2_08")).add(val(s2, "S2_09"));
        checks.add(check("附表二转出明细合计", transferSum, val(s2, "S2_10")));
        return checks;
    }

    private Map<String, BigDecimal> buildData(TaxReturn ret, String period) {
        Map<String, BigDecimal> data = new HashMap<>();
        data.put("MAIN_OUTPUT_TAX", nvl(ret.getOutputTax()));
        data.put("MAIN_INPUT_TAX", nvl(ret.getInputTax()));
        data.put("MAIN_TRANSFER_OUT", nvl(ret.getTransferOut()));
        data.put("MAIN_OPENING_CREDIT", nvl(ret.getOpeningCredit()));
        data.put("MAIN_DEDUCTIBLE_INPUT", nvl(ret.getDeductibleInput()));
        data.put("MAIN_PAYABLE", nvl(ret.getPayableTax()));
        data.put("MAIN_SURCHARGE", nvl(ret.getSurcharge()));
        data.put("MAIN_TOTAL_PAYABLE", nvl(ret.getTotalPayable()));
        data.put("MAIN_CREDIT_FORWARD", nvl(ret.getCreditForward()));

        List<SalesInvoice> sales = salesInvoiceMapper.selectList(Wrappers.<SalesInvoice>lambdaQuery()
                .eq(SalesInvoice::getTaxPeriod, period)
                .in(SalesInvoice::getStatus, 2, 3));
        Map<Long, Policy> policies = policyMapper.selectList(null).stream()
                .collect(Collectors.toMap(Policy::getId, Function.identity(), (a, b) -> a));
        BigDecimal salesNet = ZERO;
        BigDecimal salesTax = ZERO;
        BigDecimal sales6Net = ZERO;
        BigDecimal sales6Tax = ZERO;
        BigDecimal exempt = ZERO;
        BigDecimal exemptAgri = ZERO;
        BigDecimal exemptExport = ZERO;
        BigDecimal exemptOther = ZERO;
        BigDecimal redNet = ZERO;
        BigDecimal redTax = ZERO;
        for (SalesInvoice invoice : sales) {
            BigDecimal amount = nvl(invoice.getAmount());
            BigDecimal tax = nvl(invoice.getTaxAmount());
            salesNet = salesNet.add(amount);
            salesTax = salesTax.add(tax);
            if ("RED".equals(invoice.getInvoiceType())) {
                redNet = redNet.add(amount);
                redTax = redTax.add(tax);
            } else if ("EXEMPT".equals(invoice.getInvoiceType())) {
                exempt = exempt.add(amount);
                Policy policy = policies.get(invoice.getPolicyId());
                String type = policy == null ? "" : policy.getInsuranceType();
                if ("农险".equals(type)) {
                    exemptAgri = exemptAgri.add(amount);
                } else if ("出口险".equals(type)) {
                    exemptExport = exemptExport.add(amount);
                } else {
                    exemptOther = exemptOther.add(amount);
                }
            } else {
                sales6Net = sales6Net.add(amount);
                sales6Tax = sales6Tax.add(tax);
            }
        }
        data.put("MAIN_SALES_NET", salesNet);
        data.put("S1_SALES_6_NET", sales6Net);
        data.put("S1_SALES_6_TAX", sales6Tax);
        data.put("S1_SALES_EXEMPT", exempt);
        data.put("S1_SALES_RED_NET", redNet);
        data.put("S1_SALES_RED_TAX", redTax);
        data.put("S1_TOTAL_NET", salesNet);
        data.put("S1_TOTAL_TAX", salesTax);
        data.put("E_EXEMPT_AGRI", exemptAgri);
        data.put("E_EXEMPT_EXPORT", exemptExport);
        data.put("E_EXEMPT_OTHER", exemptOther);
        data.put("E_EXEMPT_TOTAL", exempt);

        List<InputInvoice> inputs = inputInvoiceMapper.selectList(Wrappers.<InputInvoice>lambdaQuery()
                .eq(InputInvoice::getTaxPeriod, period)
                .in(InputInvoice::getStatus, 2, 3));
        BigDecimal inputTotal = ZERO;
        BigDecimal special = ZERO;
        BigDecimal customs = ZERO;
        for (InputInvoice invoice : inputs) {
            BigDecimal tax = nvl(invoice.getTaxAmount());
            inputTotal = inputTotal.add(tax);
            if ("CUSTOMS".equals(invoice.getInvoiceType())) {
                customs = customs.add(tax);
            } else if ("SPECIAL".equals(invoice.getInvoiceType())) {
                special = special.add(tax);
            }
        }
        data.put("S2_INPUT_SPECIAL", special);
        data.put("S2_INPUT_CUSTOMS", customs);
        data.put("S2_INPUT_OTHER", inputTotal.subtract(special).subtract(customs));
        data.put("S2_INPUT_TOTAL", inputTotal);

        List<InputTransfer> transfers = transferMapper.selectList(Wrappers.<InputTransfer>lambdaQuery()
                .eq(InputTransfer::getTaxPeriod, period)
                .in(InputTransfer::getStatus, 2, 4));
        BigDecimal transferExempt = ZERO;
        BigDecimal transferWelfare = ZERO;
        BigDecimal transferAbnormal = ZERO;
        BigDecimal transferSimple = ZERO;
        BigDecimal transferOther = ZERO;
        for (InputTransfer transfer : transfers) {
            BigDecimal amount = nvl(transfer.getTransferAmount());
            switch (transfer.getReasonCode() == null ? "" : transfer.getReasonCode()) {
                case "EXEMPT_PROJECT", "UNDIVIDED_EXEMPT" -> transferExempt = transferExempt.add(amount);
                case "COLLECTIVE_WELFARE", "PERSONAL_CONSUMPTION" -> transferWelfare = transferWelfare.add(amount);
                case "ABNORMAL_LOSS" -> transferAbnormal = transferAbnormal.add(amount);
                case "SIMPLE_TAX" -> transferSimple = transferSimple.add(amount);
                default -> transferOther = transferOther.add(amount);
            }
        }
        data.put("S2_TRANSFER_EXEMPT", transferExempt);
        data.put("S2_TRANSFER_WELFARE", transferWelfare);
        data.put("S2_TRANSFER_ABNORMAL", transferAbnormal);
        data.put("S2_TRANSFER_SIMPLE", transferSimple);
        data.put("S2_TRANSFER_OTHER", transferOther);
        data.put("S2_TRANSFER_TOTAL", transferExempt.add(transferWelfare).add(transferAbnormal)
                .add(transferSimple).add(transferOther));

        data.put("S4_TAX_DEVICE", ZERO);
        data.put("S4_PREPAID", ZERO);
        data.put("S4_ADDITIONAL", ZERO);
        data.put("S4_TOTAL", ZERO);

        BigDecimal base = nvl(ret.getPayableTax());
        BigDecimal city = base.multiply(new BigDecimal("0.07")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal edu = base.multiply(new BigDecimal("0.03")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal local = base.multiply(new BigDecimal("0.02")).setScale(2, RoundingMode.HALF_UP);
        data.put("T_SURTAX_BASE", base);
        data.put("T_CITY_TAX", city);
        data.put("T_EDU_SURCHARGE", edu);
        data.put("T_LOCAL_EDU", local);
        data.put("T_SURTAX_TOTAL", city.add(edu).add(local));
        return data;
    }

    private Map<String, Object> check(String name, BigDecimal expected, BigDecimal actual) {
        Map<String, Object> row = new LinkedHashMap<>();
        BigDecimal diff = nvl(expected).subtract(nvl(actual));
        row.put("name", name);
        row.put("expected", nvl(expected));
        row.put("actual", nvl(actual));
        row.put("diff", diff);
        row.put("status", diff.abs().compareTo(new BigDecimal("0.01")) <= 0 ? "OK" : "DIFF");
        return row;
    }

    private BigDecimal val(Map<String, BigDecimal> map, String code) {
        return map.getOrDefault(code, ZERO);
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? ZERO : value;
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return "{}";
        }
    }
}