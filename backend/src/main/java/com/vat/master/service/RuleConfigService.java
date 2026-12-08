package com.vat.master.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vat.common.BizException;
import com.vat.master.entity.CfgChannel;
import com.vat.master.entity.CfgMapping;
import com.vat.master.entity.CfgOrgConsolidation;
import com.vat.master.entity.CfgRule;
import com.vat.master.entity.CfgTaxCalendar;
import com.vat.master.mapper.CfgChannelMapper;
import com.vat.master.mapper.CfgMappingMapper;
import com.vat.master.mapper.CfgOrgConsolidationMapper;
import com.vat.master.mapper.CfgRuleMapper;
import com.vat.master.mapper.CfgTaxCalendarMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RuleConfigService {

    private final CfgRuleMapper ruleMapper;
    private final CfgMappingMapper mappingMapper;
    private final CfgTaxCalendarMapper calendarMapper;
    private final CfgChannelMapper channelMapper;
    private final CfgOrgConsolidationMapper consolidationMapper;

    public List<CfgRule> rules() {
        return ruleMapper.selectList(Wrappers.<CfgRule>lambdaQuery()
                .orderByAsc(CfgRule::getRuleType).orderByAsc(CfgRule::getPriority));
    }

    public List<CfgMapping> mappings(String type) {
        return mappingMapper.selectList(Wrappers.<CfgMapping>lambdaQuery()
                .eq(StringUtils.hasText(type), CfgMapping::getMappingType, type)
                .orderByAsc(CfgMapping::getMappingType).orderByAsc(CfgMapping::getPriority));
    }

    public List<CfgTaxCalendar> calendars() {
        return calendarMapper.selectList(Wrappers.<CfgTaxCalendar>lambdaQuery().orderByDesc(CfgTaxCalendar::getTaxPeriod));
    }

    public List<CfgChannel> channels() {
        return channelMapper.selectList(Wrappers.<CfgChannel>lambdaQuery().orderByAsc(CfgChannel::getId));
    }

    public List<CfgOrgConsolidation> consolidation() {
        return consolidationMapper.selectList(Wrappers.<CfgOrgConsolidation>lambdaQuery().orderByAsc(CfgOrgConsolidation::getOrgId));
    }

    public void saveRule(CfgRule rule) {
        if (!StringUtils.hasText(rule.getRuleCode()) || !StringUtils.hasText(rule.getRuleName())) {
            throw new BizException("规则编码与名称不能为空");
        }
        if (rule.getStatus() == null) {
            rule.setStatus(1);
        }
        if (rule.getPriority() == null) {
            rule.setPriority(100);
        }
        if (rule.getId() == null) {
            ruleMapper.insert(rule);
        } else {
            ruleMapper.updateById(rule);
        }
    }

    public void saveMapping(CfgMapping mapping) {
        if (!StringUtils.hasText(mapping.getMappingType()) || !StringUtils.hasText(mapping.getSourceCode())) {
            throw new BizException("映射类型与源编码不能为空");
        }
        if (mapping.getStatus() == null) {
            mapping.setStatus(1);
        }
        if (mapping.getPriority() == null) {
            mapping.setPriority(100);
        }
        if (mapping.getId() == null) {
            mappingMapper.insert(mapping);
        } else {
            mappingMapper.updateById(mapping);
        }
    }

    public void saveCalendar(CfgTaxCalendar calendar) {
        if (!StringUtils.hasText(calendar.getTaxPeriod()) || calendar.getPeriodStart() == null || calendar.getPeriodEnd() == null) {
            throw new BizException("税期、起止日期不能为空");
        }
        if (!StringUtils.hasText(calendar.getStatus())) {
            calendar.setStatus("OPEN");
        }
        if (calendar.getId() == null) {
            calendarMapper.insert(calendar);
        } else {
            calendarMapper.updateById(calendar);
        }
    }

    public void saveChannel(CfgChannel channel) {
        if (!StringUtils.hasText(channel.getChannelCode()) || !StringUtils.hasText(channel.getChannelName())) {
            throw new BizException("通道编码与名称不能为空");
        }
        if (channel.getStatus() == null) {
            channel.setStatus(1);
        }
        if (channel.getTimeoutMs() == null) {
            channel.setTimeoutMs(30000);
        }
        if (channel.getId() == null) {
            channelMapper.insert(channel);
        } else {
            channelMapper.updateById(channel);
        }
    }

    public void saveConsolidation(CfgOrgConsolidation consolidation) {
        if (consolidation.getOrgId() == null) {
            throw new BizException("请选择纳税主体");
        }
        if (!StringUtils.hasText(consolidation.getConsolidationType())) {
            consolidation.setConsolidationType("BRANCH");
        }
        if (consolidation.getStatus() == null) {
            consolidation.setStatus(1);
        }
        if (consolidation.getId() == null) {
            consolidationMapper.insert(consolidation);
        } else {
            consolidationMapper.updateById(consolidation);
        }
    }
}