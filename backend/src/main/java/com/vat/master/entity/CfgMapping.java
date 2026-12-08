package com.vat.master.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("cfg_mapping")
public class CfgMapping {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String mappingType;
    private String sourceCode;
    private String sourceName;
    private String targetCode;
    private String targetName;
    private BigDecimal rate;
    private Integer priority;
    private Integer status;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}