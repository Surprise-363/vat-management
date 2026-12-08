package com.vat.source.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vat.common.PageResult;
import com.vat.output.entity.Policy;
import com.vat.output.entity.SalesInvoice;
import com.vat.output.mapper.PolicyMapper;
import com.vat.output.service.OutputService;
import com.vat.source.entity.InvoiceRequest;
import com.vat.source.mapper.InvoiceRequestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InvoiceRequestService {

    private final InvoiceRequestMapper requestMapper;
    private final PolicyMapper policyMapper;
    private final OutputService outputService;

    public PageResult<InvoiceRequest> page(long page, long size, String status, String requestType, String keyword) {
        LambdaQueryWrapper<InvoiceRequest> wrapper = Wrappers.<InvoiceRequest>lambdaQuery();
        if (StringUtils.hasText(status)) {
            wrapper.eq(InvoiceRequest::getStatus, status);
        }
        if (StringUtils.hasText(requestType)) {
            wrapper.eq(InvoiceRequest::getRequestType, requestType);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(InvoiceRequest::getRequestNo, keyword.trim())
                    .or().like(InvoiceRequest::getBuyerName, keyword.trim())
                    .or().like(InvoiceRequest::getSourceEventId, keyword.trim()));
        }
        wrapper.orderByDesc(InvoiceRequest::getId);
        Page<InvoiceRequest> result = requestMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal());
    }

    public Map<String, Object> processPending(int limit) {
        List<InvoiceRequest> requests = requestMapper.selectList(Wrappers.<InvoiceRequest>lambdaQuery()
                .eq(InvoiceRequest::getStatus, "PENDING")
                .orderByAsc(InvoiceRequest::getId)
                .last("limit " + Math.max(1, Math.min(limit, 200))));
        int success = 0;
        int failed = 0;
        for (InvoiceRequest request : requests) {
            request.setStatus("PROCESSING");
            requestMapper.updateById(request);
            try {
                if (!"SALES".equals(request.getRequestType())) {
                    throw new IllegalArgumentException("红冲请求需人工复核");
                }
                Policy policy = policyMapper.selectById(request.getPolicyId());
                if (policy == null) {
                    throw new IllegalArgumentException("关联保单不存在");
                }
                if (policy.getStatus() == null || policy.getStatus() != 1) {
                    throw new IllegalArgumentException("保单当前状态不可开票");
                }
                SalesInvoice invoice = outputService.issueInvoice(policy.getId());
                request.setStatus("ISSUED");
                request.setInvoiceId(invoice.getId());
                request.setErrorMsg(null);
                requestMapper.updateById(request);
                success++;
            } catch (Exception e) {
                request.setStatus("FAILED");
                request.setErrorMsg(e.getMessage());
                request.setRetryCount((request.getRetryCount() == null ? 0 : request.getRetryCount()) + 1);
                requestMapper.updateById(request);
                failed++;
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", requests.size());
        result.put("success", success);
        result.put("failed", failed);
        return result;
    }

    public InvoiceRequest retry(Long id) {
        InvoiceRequest request = requestMapper.selectById(id);
        if (request == null) {
            throw new com.vat.common.BizException("开票请求不存在");
        }
        request.setStatus("PENDING");
        request.setErrorMsg(null);
        requestMapper.updateById(request);
        return request;
    }
}