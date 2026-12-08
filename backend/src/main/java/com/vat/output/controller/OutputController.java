package com.vat.output.controller;

import com.vat.common.PageResult;
import com.vat.common.R;
import com.vat.output.entity.Policy;
import com.vat.output.entity.SalesInvoice;
import com.vat.output.service.OutputService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/output")
@RequiredArgsConstructor
public class OutputController {

    private final OutputService outputService;

    @GetMapping("/policies")
    @PreAuthorize("hasAuthority('vat:output:list')")
    public R<PageResult<Policy>> policies(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Integer status,
                                          @RequestParam(required = false) String taxPeriod) {
        return R.ok(outputService.pagePolicies(page, size, keyword, status, taxPeriod));
    }

    @PostMapping("/policies")
    @PreAuthorize("hasAuthority('vat:output:add')")
    public R<Policy> createPolicy(@RequestBody Policy policy) {
        return R.ok(outputService.createPolicy(policy));
    }

    @PostMapping("/policies/{id}/invoice")
    @PreAuthorize("hasAuthority('vat:output:invoice')")
    public R<SalesInvoice> issueInvoice(@PathVariable Long id) {
        return R.ok(outputService.issueInvoice(id));
    }

    @GetMapping("/invoices")
    @PreAuthorize("hasAuthority('vat:output:list')")
    public R<PageResult<SalesInvoice>> invoices(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String invoiceType,
                                                @RequestParam(required = false) String taxPeriod,
                                                @RequestParam(required = false) Integer status) {
        return R.ok(outputService.pageInvoices(page, size, keyword, invoiceType, taxPeriod, status));
    }

    @Data
    public static class RedReq {
        private String reason;
    }

    @PostMapping("/invoices/{id}/red")
    @PreAuthorize("hasAuthority('vat:output:red')")
    public R<SalesInvoice> redInvoice(@PathVariable Long id, @RequestBody RedReq req) {
        return R.ok(outputService.redInvoice(id, req.getReason()));
    }
}