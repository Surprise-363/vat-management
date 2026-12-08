package com.vat.input.controller;

import com.vat.common.PageResult;
import com.vat.common.R;
import com.vat.input.entity.InputInvoice;
import com.vat.input.entity.InputTransfer;
import com.vat.input.service.InputService;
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
@RequestMapping("/api/input")
@RequiredArgsConstructor
public class InputController {

    private final InputService inputService;

    @GetMapping("/invoices")
    @PreAuthorize("hasAuthority('vat:input:list')")
    public R<PageResult<InputInvoice>> invoices(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String category,
                                                @RequestParam(required = false) Integer status,
                                                @RequestParam(required = false) String verifyStatus,
                                                @RequestParam(required = false) String taxPeriod) {
        return R.ok(inputService.pageInvoices(page, size, keyword, category, status, verifyStatus, taxPeriod));
    }

    @PostMapping("/invoices")
    @PreAuthorize("hasAuthority('vat:input:add')")
    public R<InputInvoice> createInvoice(@RequestBody InputInvoice invoice) {
        return R.ok(inputService.createInvoice(invoice));
    }

    @PostMapping("/invoices/{id}/verify")
    @PreAuthorize("hasAuthority('vat:input:verify')")
    public R<InputInvoice> verify(@PathVariable Long id) {
        return R.ok(inputService.verifyInvoice(id));
    }

    @PostMapping("/invoices/{id}/certify")
    @PreAuthorize("hasAuthority('vat:input:certify')")
    public R<InputInvoice> certify(@PathVariable Long id) {
        return R.ok(inputService.certifyInvoice(id));
    }

    @GetMapping("/transfers")
    @PreAuthorize("hasAuthority('vat:transfer:list')")
    public R<PageResult<InputTransfer>> transfers(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) String taxPeriod,
                                                  @RequestParam(required = false) String source,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(required = false) String keyword) {
        return R.ok(inputService.pageTransfers(page, size, taxPeriod, source, status, keyword));
    }

    @PostMapping("/transfers/manual")
    @PreAuthorize("hasAuthority('vat:transfer:manual')")
    public R<InputTransfer> manual(@RequestBody InputTransfer transfer) {
        return R.ok(inputService.manualTransfer(transfer));
    }
}