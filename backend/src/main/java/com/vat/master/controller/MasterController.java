package com.vat.master.controller;

import com.vat.common.R;
import com.vat.master.entity.TaxCode;
import com.vat.master.entity.TaxOrg;
import com.vat.master.entity.TaxRate;
import com.vat.master.service.MasterService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class MasterController {

    private final MasterService masterService;

    @GetMapping("/rates")
    @PreAuthorize("hasAuthority('vat:config:list')")
    public R<List<TaxRate>> rates() {
        return R.ok(masterService.rates());
    }

    @GetMapping("/codes")
    @PreAuthorize("hasAuthority('vat:config:list')")
    public R<List<TaxCode>> codes() {
        return R.ok(masterService.codes());
    }

    @GetMapping("/orgs")
    @PreAuthorize("hasAuthority('vat:config:list')")
    public R<List<TaxOrg>> orgs() {
        return R.ok(masterService.orgs());
    }

    @PostMapping("/rates")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> addRate(@RequestBody TaxRate rate) {
        rate.setId(null);
        masterService.saveRate(rate);
        return R.ok();
    }

    @PutMapping("/rates/{id}")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> updateRate(@PathVariable Long id, @RequestBody TaxRate rate) {
        rate.setId(id);
        masterService.saveRate(rate);
        return R.ok();
    }

    @PostMapping("/codes")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> addCode(@RequestBody TaxCode code) {
        code.setId(null);
        masterService.saveCode(code);
        return R.ok();
    }

    @PutMapping("/codes/{id}")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> updateCode(@PathVariable Long id, @RequestBody TaxCode code) {
        code.setId(id);
        masterService.saveCode(code);
        return R.ok();
    }

    @PostMapping("/orgs")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> addOrg(@RequestBody TaxOrg org) {
        org.setId(null);
        masterService.saveOrg(org);
        return R.ok();
    }

    @PutMapping("/orgs/{id}")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> updateOrg(@PathVariable Long id, @RequestBody TaxOrg org) {
        org.setId(id);
        masterService.saveOrg(org);
        return R.ok();
    }
}