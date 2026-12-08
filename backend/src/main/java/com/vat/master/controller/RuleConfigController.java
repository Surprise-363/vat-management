package com.vat.master.controller;

import com.vat.common.R;
import com.vat.master.entity.CfgChannel;
import com.vat.master.entity.CfgMapping;
import com.vat.master.entity.CfgOrgConsolidation;
import com.vat.master.entity.CfgRule;
import com.vat.master.entity.CfgTaxCalendar;
import com.vat.master.service.RuleConfigService;
import com.vat.master.service.TaxPolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class RuleConfigController {

    private final RuleConfigService ruleConfigService;
    private final TaxPolicyService taxPolicyService;

    @GetMapping("/rules")
    @PreAuthorize("hasAuthority('vat:config:list')")
    public R<List<CfgRule>> rules() {
        return R.ok(ruleConfigService.rules());
    }

    @PostMapping("/rules")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> addRule(@RequestBody CfgRule rule) {
        rule.setId(null);
        ruleConfigService.saveRule(rule);
        return R.ok();
    }

    @PutMapping("/rules/{id}")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> updateRule(@PathVariable Long id, @RequestBody CfgRule rule) {
        rule.setId(id);
        ruleConfigService.saveRule(rule);
        return R.ok();
    }

    @GetMapping("/mappings")
    @PreAuthorize("hasAuthority('vat:config:list')")
    public R<List<CfgMapping>> mappings(@RequestParam(required = false) String type) {
        return R.ok(ruleConfigService.mappings(type));
    }

    @PostMapping("/mappings")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> addMapping(@RequestBody CfgMapping mapping) {
        mapping.setId(null);
        ruleConfigService.saveMapping(mapping);
        return R.ok();
    }

    @PutMapping("/mappings/{id}")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> updateMapping(@PathVariable Long id, @RequestBody CfgMapping mapping) {
        mapping.setId(id);
        ruleConfigService.saveMapping(mapping);
        return R.ok();
    }

    @GetMapping("/calendar")
    @PreAuthorize("hasAuthority('vat:config:list')")
    public R<List<CfgTaxCalendar>> calendars() {
        return R.ok(ruleConfigService.calendars());
    }

    @PostMapping("/calendar")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> addCalendar(@RequestBody CfgTaxCalendar calendar) {
        calendar.setId(null);
        ruleConfigService.saveCalendar(calendar);
        return R.ok();
    }

    @PutMapping("/calendar/{id}")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> updateCalendar(@PathVariable Long id, @RequestBody CfgTaxCalendar calendar) {
        calendar.setId(id);
        ruleConfigService.saveCalendar(calendar);
        return R.ok();
    }

    @GetMapping("/channels")
    @PreAuthorize("hasAuthority('vat:config:list')")
    public R<List<CfgChannel>> channels() {
        return R.ok(ruleConfigService.channels());
    }

    @PostMapping("/channels")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> addChannel(@RequestBody CfgChannel channel) {
        channel.setId(null);
        ruleConfigService.saveChannel(channel);
        return R.ok();
    }

    @PutMapping("/channels/{id}")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> updateChannel(@PathVariable Long id, @RequestBody CfgChannel channel) {
        channel.setId(id);
        ruleConfigService.saveChannel(channel);
        return R.ok();
    }

    @GetMapping("/consolidation")
    @PreAuthorize("hasAuthority('vat:config:list')")
    public R<List<CfgOrgConsolidation>> consolidation() {
        return R.ok(ruleConfigService.consolidation());
    }

    @PostMapping("/consolidation")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> addConsolidation(@RequestBody CfgOrgConsolidation consolidation) {
        consolidation.setId(null);
        ruleConfigService.saveConsolidation(consolidation);
        return R.ok();
    }

    @PutMapping("/consolidation/{id}")
    @PreAuthorize("hasAuthority('vat:config:edit')")
    public R<Void> updateConsolidation(@PathVariable Long id, @RequestBody CfgOrgConsolidation consolidation) {
        consolidation.setId(id);
        ruleConfigService.saveConsolidation(consolidation);
        return R.ok();
    }

    @GetMapping("/resolve-policy")
    @PreAuthorize("hasAuthority('vat:config:list')")
    public R<Map<String, Object>> resolvePolicy(@RequestParam(required = false) String insuranceType,
                                                @RequestParam(required = false) String productName) {
        return R.ok(taxPolicyService.resolvePolicy(insuranceType, productName));
    }
}