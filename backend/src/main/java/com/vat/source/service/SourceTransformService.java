package com.vat.source.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.vat.input.entity.InputInvoice;
import com.vat.input.service.InputService;
import com.vat.output.entity.Policy;
import com.vat.output.mapper.PolicyMapper;
import com.vat.output.service.OutputService;
import com.vat.source.entity.InvoiceRequest;
import com.vat.source.entity.SourceEvent;
import com.vat.source.mapper.InvoiceRequestMapper;
import com.vat.source.mapper.SourceEventMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class SourceTransformService {

    private final SourceEventMapper eventMapper;
    private final PolicyMapper policyMapper;
    private final InvoiceRequestMapper requestMapper;
    private final OutputService outputService;
    private final InputService inputService;

    @Data
    public static class TransformResult {
        private int total;
        private int success;
        private int ignored;
        private int failed;
        private List<Map<String, Object>> items = new ArrayList<>();
    }

    public TransformResult transformPending(int limit) {
        List<SourceEvent> events = eventMapper.selectList(Wrappers.<SourceEvent>lambdaQuery()
                .eq(SourceEvent::getStatus, "RECEIVED")
                .orderByAsc(SourceEvent::getId)
                .last("limit " + Math.max(1, Math.min(limit, 500))));
        TransformResult result = new TransformResult();
        result.setTotal(events.size());
        for (SourceEvent event : events) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", event.getId());
            item.put("eventType", event.getEventType());
            item.put("sourceEventId", event.getSourceEventId());
            try {
                String message = transformOne(event);
                event.setStatus("TRANSFORMED");
                event.setErrorMsg(null);
                eventMapper.updateById(event);
                result.setSuccess(result.getSuccess() + 1);
                item.put("status", "TRANSFORMED");
                item.put("message", message);
            } catch (IgnoredException e) {
                event.setStatus("IGNORED");
                event.setErrorMsg(e.getMessage());
                eventMapper.updateById(event);
                result.setIgnored(result.getIgnored() + 1);
                item.put("status", "IGNORED");
                item.put("message", e.getMessage());
            } catch (Exception e) {
                event.setStatus("ERROR");
                event.setErrorMsg(e.getMessage());
                eventMapper.updateById(event);
                result.setFailed(result.getFailed() + 1);
                item.put("status", "ERROR");
                item.put("message", e.getMessage());
            }
            result.getItems().add(item);
        }
        return result;
    }

    private String transformOne(SourceEvent event) {
        return switch (event.getEventType()) {
            case "POLICY_NEW", "POLICY_ENDORSE" -> transformPolicy(event);
            case "PREMIUM_RECEIPT" -> transformPremiumReceipt(event);
            case "CLAIM_PAYMENT", "COMMISSION_SETTLEMENT" -> transformInput(event);
            default -> throw new IgnoredException("暂不支持的事件类型：" + event.getEventType());
        };
    }

    private String transformPolicy(SourceEvent event) {
        String policyNo = StringUtils.hasText(event.getPolicyNo()) ? event.getPolicyNo().trim()
                : StringUtils.hasText(event.getBusinessNo()) ? event.getBusinessNo().trim() : null;
        if (!StringUtils.hasText(policyNo)) {
            throw new IllegalArgumentException("保单号不能为空");
        }
        if (policyMapper.selectCount(Wrappers.<Policy>lambdaQuery().eq(Policy::getPolicyNo, policyNo)) > 0) {
            throw new IgnoredException("保单已存在，跳过重复接入");
        }
        BigDecimal rate = event.getTaxRate() == null ? new BigDecimal("0.06") : event.getTaxRate();
        Policy policy = new Policy();
        policy.setPolicyNo(policyNo);
        policy.setHolderName(event.getPartyName());
        policy.setProductName(StringUtils.hasText(event.getProductName()) ? event.getProductName() : "其他险种");
        policy.setInsuranceType(StringUtils.hasText(event.getInsuranceType()) ? event.getInsuranceType() : "其他");
        policy.setOrgId(event.getOrgId() == null ? 1L : event.getOrgId());
        policy.setPremiumAmount(event.getAmount());
        policy.setTaxRate(rate);
        policy.setExemptFlag(rate.signum() == 0 ? 1 : 0);
        policy.setIssueDate(event.getEventDate());
        policy.setTaxPeriod(event.getTaxPeriod());
        policy.setRemark("源系统事件转换：" + event.getSourceSystem() + "/" + event.getSourceEventId());
        outputService.createPolicy(policy);
        return "已生成保单 " + policyNo;
    }

    private String transformPremiumReceipt(SourceEvent event) {
        if (!StringUtils.hasText(event.getPolicyNo())) {
            throw new IllegalArgumentException("预收/实收事件缺少保单号");
        }
        Policy policy = policyMapper.selectOne(Wrappers.<Policy>lambdaQuery()
                .eq(Policy::getPolicyNo, event.getPolicyNo()).last("limit 1"));
        if (policy == null) {
            throw new IllegalArgumentException("未找到保单 " + event.getPolicyNo());
        }
        if (requestMapper.selectCount(Wrappers.<InvoiceRequest>lambdaQuery()
                .eq(InvoiceRequest::getSourceSystem, event.getSourceSystem())
                .eq(InvoiceRequest::getSourceEventId, event.getSourceEventId())) > 0) {
            throw new IgnoredException("开票请求已存在，幂等跳过");
        }
        InvoiceRequest request = new InvoiceRequest();
        request.setRequestNo("REQ" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%02d", ThreadLocalRandom.current().nextInt(100)));
        request.setRequestType("SALES");
        request.setSourceSystem(event.getSourceSystem());
        request.setSourceEventId(event.getSourceEventId());
        request.setPolicyId(policy.getId());
        request.setOrgId(policy.getOrgId());
        request.setBuyerName(StringUtils.hasText(event.getPartyName()) ? event.getPartyName() : policy.getHolderName());
        request.setAmount(policy.getNetAmount());
        request.setTaxRate(policy.getTaxRate());
        request.setTaxAmount(policy.getTaxAmount());
        request.setTotalAmount(policy.getPremiumAmount());
        request.setTaxPeriod(StringUtils.hasText(event.getTaxPeriod()) ? event.getTaxPeriod() : policy.getTaxPeriod());
        request.setStatus("PENDING");
        request.setRetryCount(0);
        requestMapper.insert(request);
        return "已生成开票请求 " + request.getRequestNo();
    }

    private String transformInput(SourceEvent event) {
        String invoiceNo = (StringUtils.hasText(event.getBusinessNo()) ? event.getBusinessNo() : event.getSourceEventId())
                + "-INV";
        if (inputService.pageInvoices(1, 1, invoiceNo, null, null, null, null).getTotal() > 0) {
            throw new IgnoredException("进项发票已存在，幂等跳过");
        }
        InputInvoice invoice = new InputInvoice();
        invoice.setInvoiceCode("SRC");
        invoice.setInvoiceNo(invoiceNo);
        invoice.setSupplierName(event.getPartyName());
        invoice.setInvoiceType("SPECIAL");
        invoice.setCategory(StringUtils.hasText(event.getCategory()) ? event.getCategory() : "其他");
        invoice.setAmount(event.getAmount());
        invoice.setTaxRate(event.getTaxRate() == null ? BigDecimal.ZERO : event.getTaxRate());
        invoice.setTaxAmount(event.getTaxAmount() == null ? BigDecimal.ZERO : event.getTaxAmount());
        invoice.setInvoiceDate(event.getEventDate());
        invoice.setTaxPeriod(event.getTaxPeriod());
        invoice.setSource(event.getEventType());
        invoice.setRemark("源系统事件转换：" + event.getSourceSystem() + "/" + event.getSourceEventId());
        inputService.createInvoice(invoice);
        return "已生成进项发票 " + invoiceNo;
    }

    private static class IgnoredException extends RuntimeException {
        IgnoredException(String message) {
            super(message);
        }
    }
}