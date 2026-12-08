package com.vat.input.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vat.common.BizException;
import com.vat.input.entity.InputInvoice;
import com.vat.input.entity.InputTransfer;
import com.vat.input.entity.IntegrationLog;
import com.vat.input.mapper.InputInvoiceMapper;
import com.vat.input.mapper.InputTransferMapper;
import com.vat.input.mapper.IntegrationLogMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class IntegrationService {

    private final InputInvoiceMapper invoiceMapper;
    private final InputTransferMapper transferMapper;
    private final IntegrationLogMapper logMapper;
    private final InputService inputService;
    private final ObjectMapper objectMapper;

    @Data
    public static class FeeItem {
        private String invoiceCode;
        private String invoiceNo;
        private String sourceBillNo;
        private String reasonCode;
        private BigDecimal transferAmount;
        private String remark;
    }

    @Data
    public static class FeeControlReq {
        private String idempotencyKey;
        private String sourceSystem;
        private List<FeeItem> items;
    }

    @Data
    public static class PaymentReq {
        private String idempotencyKey;
        private String taxPeriod;
        private BigDecimal exemptSales;
        private BigDecimal totalSales;
        private BigDecimal undividedInputTax;
        private BigDecimal transferAmount;
        private String remark;
    }

    public Map<String, Object> feeControl(FeeControlReq req) {
        if (req == null || req.getItems() == null || req.getItems().isEmpty()) {
            throw new BizException("推送明细不能为空");
        }
        String idempotencyKey = key(req.getIdempotencyKey(), "FEE");
        if (alreadyProcessed(idempotencyKey, "FEE_CONTROL")) {
            return Map.of("duplicate", true, "message", "重复推送，已按幂等键返回");
        }

        List<Map<String, Object>> results = new ArrayList<>();
        int success = 0;
        int failed = 0;
        for (int i = 0; i < req.getItems().size(); i++) {
            FeeItem item = req.getItems().get(i);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("invoiceNo", item.getInvoiceNo());
            row.put("sourceBillNo", item.getSourceBillNo());
            try {
                if (!StringUtils.hasText(item.getInvoiceNo())) {
                    throw new BizException("发票号码不能为空");
                }
                InputInvoice invoice = invoiceMapper.selectOne(Wrappers.<InputInvoice>lambdaQuery()
                        .eq(InputInvoice::getInvoiceNo, item.getInvoiceNo().trim())
                        .eq(StringUtils.hasText(item.getInvoiceCode()), InputInvoice::getInvoiceCode, item.getInvoiceCode())
                        .last("limit 1"));
                if (invoice == null) {
                    throw new BizException("未找到对应进项发票");
                }
                if (item.getTransferAmount() == null || item.getTransferAmount().signum() <= 0) {
                    throw new BizException("转出税额必须大于 0");
                }
                inputService.validateInvoiceTransfer(invoice, item.getTransferAmount(), null);

                InputTransfer transfer = new InputTransfer();
                transfer.setTaxPeriod(invoice.getTaxPeriod());
                transfer.setSource("FEE_CONTROL");
                transfer.setSourceBillNo(item.getSourceBillNo());
                transfer.setInputInvoiceId(invoice.getId());
                transfer.setInvoiceNo(invoice.getInvoiceNo());
                transfer.setReasonCode(StringUtils.hasText(item.getReasonCode()) ? item.getReasonCode() : "OTHER");
                transfer.setReasonName(InputService.reasonName(transfer.getReasonCode()));
                transfer.setTransferAmount(item.getTransferAmount().setScale(2, RoundingMode.HALF_UP));
                transfer.setStatus(2);
                transfer.setExternalId(idempotencyKey + "#" + i);
                transfer.setIdempotencyKey(idempotencyKey + "#" + i);
                transfer.setVersion(1);
                transfer.setRemark(item.getRemark());
                transferMapper.insert(transfer);
                row.put("status", "SUCCESS");
                row.put("transferId", transfer.getId());
                success++;
            } catch (Exception e) {
                row.put("status", "FAILED");
                row.put("message", e.getMessage());
                failed++;
            }
            results.add(row);
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("duplicate", false);
        response.put("successCount", success);
        response.put("failedCount", failed);
        response.put("items", results);
        log("FEE_CONTROL", "IN", "INPUT_TRANSFER", req.getSourceSystem(), idempotencyKey, req, response,
                failed == 0 ? "SUCCESS" : (success == 0 ? "FAILED" : "PARTIAL"), null);
        return response;
    }

    public InputTransfer payment(PaymentReq req) {
        if (req == null || !StringUtils.hasText(req.getTaxPeriod())) {
            throw new BizException("所属税期不能为空");
        }
        if (req.getTotalSales() == null || req.getTotalSales().signum() <= 0) {
            throw new BizException("全部销售额必须大于 0");
        }
        if (req.getExemptSales() == null || req.getExemptSales().signum() < 0
                || req.getUndividedInputTax() == null || req.getUndividedInputTax().signum() < 0
                || req.getTransferAmount() == null || req.getTransferAmount().signum() < 0) {
            throw new BizException("免税销售额、无法划分进项与转出税额不能为负");
        }
        BigDecimal expected = req.getUndividedInputTax()
                .multiply(req.getExemptSales())
                .divide(req.getTotalSales(), 2, RoundingMode.HALF_UP);
        if (req.getTransferAmount().subtract(expected).abs().compareTo(new BigDecimal("0.05")) > 0) {
            throw new BizException("转出金额与比例计算结果不一致，应为 " + expected);
        }
        String idempotencyKey = key(req.getIdempotencyKey(), "PAY");
        if (alreadyProcessed(idempotencyKey, "PAYMENT")) {
            InputTransfer existing = transferMapper.selectOne(Wrappers.<InputTransfer>lambdaQuery()
                    .eq(InputTransfer::getIdempotencyKey, idempotencyKey).last("limit 1"));
            if (existing != null) {
                return existing;
            }
        }
        InputTransfer transfer = new InputTransfer();
        transfer.setTaxPeriod(req.getTaxPeriod());
        transfer.setSource("PAYMENT");
        transfer.setSourceBillNo("PAY-" + req.getTaxPeriod());
        transfer.setReasonCode("UNDIVIDED_EXEMPT");
        transfer.setReasonName(InputService.reasonName("UNDIVIDED_EXEMPT"));
        transfer.setTransferAmount(req.getTransferAmount().setScale(2, RoundingMode.HALF_UP));
        transfer.setExemptSales(req.getExemptSales());
        transfer.setTotalSales(req.getTotalSales());
        transfer.setUndividedInputTax(req.getUndividedInputTax());
        transfer.setRatio(req.getExemptSales().divide(req.getTotalSales(), 4, RoundingMode.HALF_UP));
        transfer.setStatus(2);
        transfer.setExternalId(idempotencyKey);
        transfer.setIdempotencyKey(idempotencyKey);
        transfer.setVersion(1);
        transfer.setRemark(req.getRemark());
        transferMapper.insert(transfer);
        log("PAYMENT", "IN", "UNDIVIDED_TRANSFER", "PAYMENT", idempotencyKey, req, transfer, "SUCCESS", null);
        return transfer;
    }

    private boolean alreadyProcessed(String key, String channel) {
        return logMapper.selectCount(Wrappers.<IntegrationLog>lambdaQuery()
                .eq(IntegrationLog::getIdempotencyKey, key)
                .eq(IntegrationLog::getChannel, channel)
                .eq(IntegrationLog::getStatus, "SUCCESS")) > 0;
    }

    private String key(String key, String prefix) {
        return StringUtils.hasText(key) ? key.trim()
                : prefix + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"))
                + "-" + ThreadLocalRandom.current().nextInt(1000);
    }

    private void log(String channel, String direction, String action, String sourceSystem, String key,
                     Object request, Object response, String status, String error) {
        IntegrationLog log = new IntegrationLog();
        log.setChannel(channel);
        log.setDirection(direction);
        log.setAction(action);
        log.setSourceSystem(sourceSystem);
        log.setIdempotencyKey(key);
        log.setRequestBody(toJson(request));
        log.setResponseBody(toJson(response));
        log.setStatus(status);
        log.setErrorMsg(error);
        logMapper.insert(log);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return String.valueOf(value);
        }
    }
}