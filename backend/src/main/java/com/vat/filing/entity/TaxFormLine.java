package com.vat.filing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("tax_form_line")
public class TaxFormLine {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long templateId;
    private String lineCode;
    private String parentCode;
    private String lineName;
    private String lineType;
    private Integer sortNo;
    private String dataSource;
    private String remark;
}