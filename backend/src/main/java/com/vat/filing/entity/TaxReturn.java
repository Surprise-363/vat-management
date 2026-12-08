package com.vat.filing.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("tax_return")
public class TaxReturn {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String taxPeriod;
    private Long orgId;
    private BigDecimal outputTax;
    private BigDecimal inputTax;
    private BigDecimal transferOut;
    private BigDecimal openingCredit;
    private BigDecimal deductibleInput;
    private BigDecimal payableTax;
    private BigDecimal surcharge;
    private BigDecimal totalPayable;
    private BigDecimal creditForward;
    private Integer status;
    private String taxBureauNo;
    private LocalDateTime submittedAt;
    private LocalDateTime paidAt;
    private String voucherNo;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String orgName;
}