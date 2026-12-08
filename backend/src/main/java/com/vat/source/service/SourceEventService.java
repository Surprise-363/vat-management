package com.vat.source.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vat.common.BizException;
import com.vat.common.PageResult;
import com.vat.source.entity.SourceEvent;
import com.vat.source.mapper.SourceEventMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class SourceEventService {

    private final SourceEventMapper eventMapper;

    @Data
    public static class SourceEventBatchReq {
        private String sourceSystem;
        private List<SourceEvent> events;
    }

    public PageResult<SourceEvent> page(long page, long size, String status, String eventType, String keyword) {
        LambdaQueryWrapper<SourceEvent> wrapper = Wrappers.<SourceEvent>lambdaQuery();
        if (StringUtils.hasText(status)) {
            wrapper.eq(SourceEvent::getStatus, status);
        }
        if (StringUtils.hasText(eventType)) {
            wrapper.eq(SourceEvent::getEventType, eventType);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SourceEvent::getBusinessNo, keyword.trim())
                    .or().like(SourceEvent::getPolicyNo, keyword.trim())
                    .or().like(SourceEvent::getPartyName, keyword.trim()));
        }
        wrapper.orderByDesc(SourceEvent::getId);
        Page<SourceEvent> result = eventMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal());
    }

    public Map<String, Object> ingest(SourceEventBatchReq req) {
        if (req == null || req.getEvents() == null || req.getEvents().isEmpty()) {
            throw new BizException("接入事件不能为空");
        }
        String sourceSystem = StringUtils.hasText(req.getSourceSystem()) ? req.getSourceSystem().trim() : "MANUAL";
        int accepted = 0;
        int duplicated = 0;
        List<String> errors = new ArrayList<>();
        for (SourceEvent event : req.getEvents()) {
            try {
                if (!StringUtils.hasText(event.getEventType()) || !StringUtils.hasText(event.getSourceEventId())) {
                    throw new BizException("eventType 与 sourceEventId 不能为空");
                }
                long exists = eventMapper.selectCount(Wrappers.<SourceEvent>lambdaQuery()
                        .eq(SourceEvent::getSourceSystem, sourceSystem)
                        .eq(SourceEvent::getSourceEventId, event.getSourceEventId()));
                if (exists > 0) {
                    duplicated++;
                    continue;
                }
                event.setId(null);
                event.setSourceSystem(sourceSystem);
                event.setStatus("RECEIVED");
                event.setErrorMsg(null);
                event.setEventDate(event.getEventDate() == null ? LocalDate.now() : event.getEventDate());
                event.setTaxPeriod(StringUtils.hasText(event.getTaxPeriod())
                        ? event.getTaxPeriod() : event.getEventDate().format(DateTimeFormatter.ofPattern("yyyy-MM")));
                eventMapper.insert(event);
                accepted++;
            } catch (Exception e) {
                errors.add(event.getSourceEventId() + ":" + e.getMessage());
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("sourceSystem", sourceSystem);
        result.put("accepted", accepted);
        result.put("duplicated", duplicated);
        result.put("failed", errors.size());
        result.put("errors", errors);
        return result;
    }

    public SourceEvent retry(Long id) {
        SourceEvent event = eventMapper.selectById(id);
        if (event == null) {
            throw new BizException("源事件不存在");
        }
        event.setStatus("RECEIVED");
        event.setErrorMsg(null);
        eventMapper.updateById(event);
        return event;
    }

    public Map<String, Object> simulate() {
        String suffix = String.valueOf(System.currentTimeMillis()).substring(7);
        String today = LocalDate.now().toString();
        String period = today.substring(0, 7);
        List<SourceEvent> events = new ArrayList<>();

        SourceEvent policy = new SourceEvent();
        policy.setEventType("POLICY_NEW");
        policy.setSourceEventId("SIM-POL-" + suffix);
        policy.setBusinessNo("P" + System.currentTimeMillis());
        policy.setPolicyNo(policy.getBusinessNo());
        policy.setOrgId(1L);
        policy.setPartyName("模拟投保人-" + suffix);
        policy.setProductName("企业财产一切险");
        policy.setInsuranceType("企财险");
        policy.setAmount(new BigDecimal("30000.00"));
        policy.setTaxRate(new BigDecimal("0.0600"));
        policy.setTaxAmount(new BigDecimal("1698.11"));
        policy.setEventDate(LocalDate.now());
        policy.setTaxPeriod(period);
        policy.setPayloadJson("{\"source\":\"simulate\",\"scene\":\"policy-new\"}");
        events.add(policy);

        SourceEvent claim = new SourceEvent();
        claim.setEventType("CLAIM_PAYMENT");
        claim.setSourceEventId("SIM-CLM-" + suffix);
        claim.setBusinessNo("CLM" + System.currentTimeMillis());
        claim.setOrgId(2L);
        claim.setPartyName("模拟维修供应商-" + suffix);
        claim.setCategory("车险维修");
        claim.setAmount(new BigDecimal("5000.00"));
        claim.setTaxRate(new BigDecimal("0.1300"));
        claim.setTaxAmount(new BigDecimal("650.00"));
        claim.setEventDate(LocalDate.now());
        claim.setTaxPeriod(period);
        claim.setPayloadJson("{\"source\":\"simulate\",\"scene\":\"claim-payment\"}");
        events.add(claim);

        SourceEventBatchReq req = new SourceEventBatchReq();
        req.setSourceSystem("SIMULATOR");
        req.setEvents(events);
        return ingest(req);
    }
}