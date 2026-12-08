package com.vat.taxbureau;

import java.math.BigDecimal;

public interface TaxBureauGateway {

    InvoiceResult issueInvoice(InvoiceCommand command);

    VerifyResult verifyInvoice(VerifyCommand command);

    SubmitResult submitReturn(SubmitCommand command);

    PayResult pay(PayCommand command);

    String mode();

    record InvoiceCommand(Long invoiceId, String invoiceNo, String invoiceCode, String buyerName,
                          BigDecimal amount, BigDecimal taxRate, BigDecimal taxAmount, BigDecimal totalAmount,
                          String invoiceType, String taxPeriod, Long orgId) {
    }

    record InvoiceResult(boolean success, String serial, String message) {
    }

    record VerifyCommand(String invoiceCode, String invoiceNo, BigDecimal totalAmount, String invoiceDate) {
    }

    record VerifyResult(boolean success, String status, String message) {
    }

    record SubmitCommand(Long returnId, String taxPeriod, BigDecimal payableTax, BigDecimal totalPayable) {
    }

    record SubmitResult(boolean success, String taxBureauNo, String message) {
    }

    record PayCommand(Long returnId, String taxPeriod, BigDecimal amount) {
    }

    record PayResult(boolean success, String voucherNo, String message) {
    }
}