package com.vat.taxbureau;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vat.input.entity.IntegrationLog;
import com.vat.input.mapper.IntegrationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Component
@RequiredArgsConstructor
public class MockTaxBureauGateway implements TaxBureauGateway {

    private final IntegrationLogMapper logMapper;
    private final ObjectMapper objectMapper;

    @Override
    public InvoiceResult issueInvoice(InvoiceCommand command) {
        boolean success = command.invoiceNo() == null || !command.invoiceNo().contains("FAIL");
        String serial = success ? "TB" + timestamp() + random(4) : null;
        String message = success ? "税局开票成功（模拟）" : "税局开票失败：票面信息校验不通过（模拟）";
        log("ISSUE_INVOICE", command.invoiceNo(), command, new InvoiceResult(success, serial, message), success, message);
        return new InvoiceResult(success, serial, message);
    }

    @Override
    public VerifyResult verifyInvoice(VerifyCommand command) {
        boolean success = command.invoiceNo() != null && !command.invoiceNo().contains("BAD");
        String status = success ? "VERIFIED" : "FAILED";
        String message = success ? "查验一致（模拟）" : "查验失败：发票状态异常（模拟）";
        log("VERIFY_INVOICE", command.invoiceNo(), command, new VerifyResult(success, status, message), success, message);
        return new VerifyResult(success, status, message);
    }

    @Override
    public SubmitResult submitReturn(SubmitCommand command) {
        boolean success = command.payableTax() != null && command.payableTax().signum() >= 0;
        String taxBureauNo = success ? "RET" + timestamp() + random(3) : null;
        String message = success ? "申报受理成功（模拟）" : "申报失败：应纳税额异常（模拟）";
        log("SUBMIT_RETURN", command.taxPeriod(), command, new SubmitResult(success, taxBureauNo, message), success, message);
        return new SubmitResult(success, taxBureauNo, message);
    }

    @Override
    public PayResult pay(PayCommand command) {
        boolean success = command.amount() != null && command.amount().signum() >= 0;
        String voucherNo = success ? "PAY" + timestamp() + random(3) : null;
        String message = success ? "缴款成功（模拟）" : "缴款失败（模拟）";
        log("PAY_TAX", command.taxPeriod(), command, new PayResult(success, voucherNo, message), success, message);
        return new PayResult(success, voucherNo, message);
    }

    @Override
    public String mode() {
        return "mock";
    }

    private void log(String action, String externalId, Object request, Object response, boolean success, String message) {
        IntegrationLog log = new IntegrationLog();
        log.setChannel("TAX_BUREAU");
        log.setDirection("OUT");
        log.setAction(action);
        log.setSourceSystem("VAT_MANAGEMENT");
        log.setExternalId(externalId);
        log.setRequestBody(toJson(request));
        log.setResponseBody(toJson(response));
        log.setStatus(success ? "SUCCESS" : "FAILED");
        log.setErrorMsg(success ? null : message);
        logMapper.insert(log);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return String.valueOf(value);
        }
    }

    private String timestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    private String random(int length) {
        int bound = (int) Math.pow(10, length);
        return String.format("%0" + length + "d", ThreadLocalRandom.current().nextInt(bound));
    }
}