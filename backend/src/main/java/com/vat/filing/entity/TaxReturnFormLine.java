package com.vat.filing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("tax_return_form_line")
public class TaxReturnFormLine {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long formId;
    private String lineCode;
    private String lineName;
    private Integer sortNo;
    private BigDecimal amount;
    private String dataSource;
    private String remark;
}