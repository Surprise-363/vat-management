package com.vat.batch.controller;

import com.vat.batch.entity.BatchJob;
import com.vat.batch.entity.BatchJobInstance;
import com.vat.batch.service.BatchJobService;
import com.vat.common.PageResult;
import com.vat.common.R;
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
@RequestMapping("/api/batch")
@RequiredArgsConstructor
public class BatchController {

    private final BatchJobService batchJobService;

    @GetMapping("/jobs")
    @PreAuthorize("hasAuthority('vat:batch:list')")
    public R<List<BatchJob>> jobs() {
        return R.ok(batchJobService.jobs());
    }

    @PostMapping("/jobs/{code}/run")
    @PreAuthorize("hasAuthority('vat:batch:run')")
    public R<BatchJobInstance> run(@PathVariable String code,
                                   @RequestBody(required = false) Map<String, Object> params) {
        return R.ok(batchJobService.run(code, "MANUAL", params == null ? Map.of() : params));
    }

    @PostMapping("/jobs/{id}/toggle")
    @PreAuthorize("hasAuthority('vat:batch:run')")
    public R<BatchJob> toggle(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Object value = body == null ? null : body.get("enabled");
        int enabled = value != null && ("1".equals(String.valueOf(value)) || "true".equalsIgnoreCase(String.valueOf(value))) ? 1 : 0;
        return R.ok(batchJobService.toggle(id, enabled));
    }

    @GetMapping("/instances")
    @PreAuthorize("hasAuthority('vat:batch:list')")
    public R<PageResult<BatchJobInstance>> instances(@RequestParam(defaultValue = "1") long page,
                                                     @RequestParam(defaultValue = "10") long size,
                                                     @RequestParam(required = false) String jobCode,
                                                     @RequestParam(required = false) String status) {
        return R.ok(batchJobService.instances(page, size, jobCode, status));
    }

    @GetMapping("/instances/{id}")
    @PreAuthorize("hasAuthority('vat:batch:list')")
    public R<Map<String, Object>> instance(@PathVariable Long id) {
        return R.ok(batchJobService.instanceDetail(id));
    }
}