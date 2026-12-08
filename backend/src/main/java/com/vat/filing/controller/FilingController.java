package com.vat.filing.controller;

import com.vat.common.PageResult;
import com.vat.common.R;
import com.vat.filing.entity.TaxReturn;
import com.vat.filing.entity.TaxReturnForm;
import com.vat.filing.service.FilingService;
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

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/filing")
@RequiredArgsConstructor
public class FilingController {

    private final FilingService filingService;

    @GetMapping("/returns")
    @PreAuthorize("hasAuthority('vat:filing:list')")
    public R<PageResult<TaxReturn>> returns(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String taxPeriod,
                                            @RequestParam(required = false) Integer status) {
        return R.ok(filingService.page(page, size, taxPeriod, status));
    }

    @Data
    public static class GenerateReq {
        private String taxPeriod;
        private Long orgId;
    }

    @PostMapping("/returns/generate")
    @PreAuthorize("hasAuthority('vat:filing:generate')")
    public R<TaxReturn> generate(@RequestBody GenerateReq req) {
        return R.ok(filingService.generate(req.getTaxPeriod(), req.getOrgId()));
    }

    @PostMapping("/returns/{id}/submit")
    @PreAuthorize("hasAuthority('vat:filing:submit')")
    public R<TaxReturn> submit(@PathVariable Long id) {
        return R.ok(filingService.submit(id));
    }

    @PostMapping("/returns/{id}/pay")
    @PreAuthorize("hasAuthority('vat:filing:pay')")
    public R<TaxReturn> pay(@PathVariable Long id) {
        return R.ok(filingService.pay(id));
    }

    @GetMapping("/returns/{id}")
    @PreAuthorize("hasAuthority('vat:filing:list')")
    public R<TaxReturn> detail(@PathVariable Long id) {
        return R.ok(filingService.detail(id));
    }

    @GetMapping("/recon")
    @PreAuthorize("hasAuthority('vat:recon:view')")
    public R<Map<String, Object>> recon(@RequestParam String taxPeriod) {
        return R.ok(filingService.reconciliation(taxPeriod));
    }

    @GetMapping("/returns/{id}/forms")
    @PreAuthorize("hasAuthority('vat:filing:list')")
    public R<List<TaxReturnForm>> forms(@PathVariable Long id) {
        return R.ok(filingService.forms(id));
    }

    @GetMapping("/returns/{id}/validate")
    @PreAuthorize("hasAuthority('vat:filing:list')")
    public R<List<Map<String, Object>>> validate(@PathVariable Long id) {
        return R.ok(filingService.validateForms(id));
    }

    @GetMapping("/templates")
    @PreAuthorize("hasAuthority('vat:filing:list')")
    public R<List<Map<String, Object>>> templates() {
        return R.ok(filingService.templates());
    }
}