package com.vat.batch.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vat.batch.entity.BatchJob;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BatchJobMapper extends BaseMapper<BatchJob> {
}