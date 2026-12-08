package com.vat.master.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vat.master.entity.CfgMapping;
import com.vat.master.entity.CfgRule;
import com.vat.master.mapper.CfgMappingMapper;
import com.vat.master.mapper.CfgRuleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TaxPolicyService {

    private final CfgMappingMapper mappingMapper;
    private final CfgRuleMapper ruleMapper;

    public Map<String, Object> resolvePolicy(String insuranceType, String productName) {
        List<String> keys = new ArrayList<>();
        if (StringUtils.hasText(insuranceType)) {
            keys.add(insuranceType.trim());
        }
        if (StringUtils.hasText(productName)) {
            keys.add(productName.trim());
        }
        CfgMapping mapping = keys.isEmpty() ? null : mappingMapper.selectOne(Wrappers.<CfgMapping>lambdaQuery()
                .eq(CfgMapping::getMappingType, "PRODUCT_TAX_CODE")
                .in(CfgMapping::getSourceCode, keys)
                .eq(CfgMapping::getStatus, 1)
                .orderByAsc(CfgMapping::getPriority)
                .last("limit 1"));

        boolean exempt = false;
        String ruleName = null;
        List<CfgRule> rules = ruleMapper.selectList(Wrappers.<CfgRule>lambdaQuery()
                .eq(CfgRule::getRuleType, "EXEMPTION")
                .eq(CfgRule::getStatus, 1)
                .orderByAsc(CfgRule::getPriority));
        for (CfgRule rule : rules) {
            String condition = rule.getConditionJson() == null ? "" : rule.getConditionJson();
            for (String key : keys) {
                if (condition.contains("\"" + key + "\"")) {
                    exempt = true;
                    ruleName = rule.getRuleName();
                    break;
                }
            }
            if (exempt) {
                break;
            }
        }

        BigDecimal rate = mapping != null && mapping.getRate() != null ? mapping.getRate() : new BigDecimal("0.0600");
        if (exempt || rate.signum() == 0) {
            exempt = true;
            rate = BigDecimal.ZERO;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("insuranceType", insuranceType);
        result.put("productName", productName);
        result.put("taxRate", rate);
        result.put("taxCode", mapping == null ? (exempt ? "0000000" : "3060101") : mapping.getTargetCode());
        result.put("taxName", mapping == null ? (exempt ? "免税项目" : "保险服务") : mapping.getTargetName());
        result.put("exempt", exempt);
        result.put("ruleName", ruleName);
        result.put("mappingMatched", mapping != null);
        return result;
    }
}