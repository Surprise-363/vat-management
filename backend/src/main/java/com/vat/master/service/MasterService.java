package com.vat.master.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vat.common.BizException;
import com.vat.master.entity.TaxCode;
import com.vat.master.entity.TaxOrg;
import com.vat.master.entity.TaxRate;
import com.vat.master.mapper.TaxCodeMapper;
import com.vat.master.mapper.TaxOrgMapper;
import com.vat.master.mapper.TaxRateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MasterService {

    private final TaxRateMapper rateMapper;
    private final TaxCodeMapper codeMapper;
    private final TaxOrgMapper orgMapper;

    public List<TaxRate> rates() {
        return rateMapper.selectList(Wrappers.<TaxRate>lambdaQuery().orderByAsc(TaxRate::getRate));
    }

    public List<TaxCode> codes() {
        return codeMapper.selectList(Wrappers.<TaxCode>lambdaQuery().orderByAsc(TaxCode::getCode));
    }

    public List<TaxOrg> orgs() {
        return orgMapper.selectList(Wrappers.<TaxOrg>lambdaQuery().orderByAsc(TaxOrg::getId));
    }

    public void saveRate(TaxRate rate) {
        if (!StringUtils.hasText(rate.getName()) || rate.getRate() == null) {
            throw new BizException("税率名称与税率不能为空");
        }
        if (rate.getId() == null) {
            rateMapper.insert(rate);
        } else {
            rateMapper.updateById(rate);
        }
    }

    public void saveCode(TaxCode code) {
        if (!StringUtils.hasText(code.getCode()) || !StringUtils.hasText(code.getName())) {
            throw new BizException("税收分类编码与名称不能为空");
        }
        Long exists = codeMapper.selectCount(Wrappers.<TaxCode>lambdaQuery()
                .eq(TaxCode::getCode, code.getCode().trim())
                .ne(code.getId() != null, TaxCode::getId, code.getId()));
        if (exists > 0) {
            throw new BizException("税收分类编码已存在");
        }
        if (code.getId() == null) {
            codeMapper.insert(code);
        } else {
            codeMapper.updateById(code);
        }
    }

    public void saveOrg(TaxOrg org) {
        if (!StringUtils.hasText(org.getCode()) || !StringUtils.hasText(org.getName())) {
            throw new BizException("机构编码与名称不能为空");
        }
        Long exists = orgMapper.selectCount(Wrappers.<TaxOrg>lambdaQuery()
                .eq(TaxOrg::getCode, org.getCode().trim())
                .ne(org.getId() != null, TaxOrg::getId, org.getId()));
        if (exists > 0) {
            throw new BizException("机构编码已存在");
        }
        if (org.getId() == null) {
            orgMapper.insert(org);
        } else {
            orgMapper.updateById(org);
        }
    }
}