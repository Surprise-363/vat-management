package com.vat.batch.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vat.batch.entity.BatchJobInstance;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BatchJobInstanceMapper extends BaseMapper<BatchJobInstance> {
}