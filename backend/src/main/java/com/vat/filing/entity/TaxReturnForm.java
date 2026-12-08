package com.vat.filing.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("tax_return_form")
public class TaxReturnForm {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long returnId;
    private Long templateId;
    private String formCode;
    private String formName;
    private String formType;
    private String version;
    private String status;
    private LocalDateTime generatedAt;
    private String dataJson;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private List<TaxReturnFormLine> lines;
}