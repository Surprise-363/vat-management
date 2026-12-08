package com.vat.output.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vat.output.entity.Policy;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PolicyMapper extends BaseMapper<Policy> {
}