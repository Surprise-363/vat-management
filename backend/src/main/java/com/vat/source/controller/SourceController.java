package com.vat.source.controller;

import com.vat.common.PageResult;
import com.vat.common.R;
import com.vat.source.entity.InvoiceRequest;
import com.vat.source.entity.SourceEvent;
import com.vat.source.service.InvoiceRequestService;
import com.vat.source.service.SourceEventService;
import com.vat.source.service.SourceTransformService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/source")
@RequiredArgsConstructor
public class SourceController {

    private final SourceEventService eventService;
    private final SourceTransformService transformService;
    private final InvoiceRequestService requestService;

    @GetMapping("/events")
    @PreAuthorize("hasAuthority('vat:source:list')")
    public R<PageResult<SourceEvent>> events(@RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) String status,
                                             @RequestParam(required = false) String eventType,
                                             @RequestParam(required = false) String keyword) {
        return R.ok(eventService.page(page, size, status, eventType, keyword));
    }

    @PostMapping("/events/import")
    @PreAuthorize("hasAuthority('vat:source:import')")
    public R<Map<String, Object>> importEvents(@RequestBody SourceEventService.SourceEventBatchReq req) {
        return R.ok(eventService.ingest(req));
    }

    @PostMapping("/events/simulate")
    @PreAuthorize("hasAuthority('vat:source:import')")
    public R<Map<String, Object>> simulate() {
        return R.ok(eventService.simulate());
    }

    @PostMapping("/events/{id}/retry")
    @PreAuthorize("hasAuthority('vat:source:transform')")
    public R<SourceEvent> retryEvent(@PathVariable Long id) {
        return R.ok(eventService.retry(id));
    }

    @PostMapping("/transform")
    @PreAuthorize("hasAuthority('vat:source:transform')")
    public R<SourceTransformService.TransformResult> transform(@RequestParam(defaultValue = "100") int limit) {
        return R.ok(transformService.transformPending(limit));
    }

    @GetMapping("/requests")
    @PreAuthorize("hasAuthority('vat:source:list')")
    public R<PageResult<InvoiceRequest>> requests(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) String status,
                                                  @RequestParam(required = false) String requestType,
                                                  @RequestParam(required = false) String keyword) {
        return R.ok(requestService.page(page, size, status, requestType, keyword));
    }

    @PostMapping("/requests/process")
    @PreAuthorize("hasAuthority('vat:source:transform')")
    public R<Map<String, Object>> process(@RequestParam(defaultValue = "50") int limit) {
        return R.ok(requestService.processPending(limit));
    }

    @PostMapping("/requests/{id}/retry")
    @PreAuthorize("hasAuthority('vat:source:transform')")
    public R<InvoiceRequest> retry(@PathVariable Long id) {
        return R.ok(requestService.retry(id));
    }
}