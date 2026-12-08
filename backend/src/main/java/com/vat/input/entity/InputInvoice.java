package com.vat.input.entity;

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
@TableName("input_invoice")
public class InputInvoice {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String invoiceCode;
    private String invoiceNo;
    private String supplierName;
    private String supplierTaxNo;
    private String invoiceType;
    private String category;
    private BigDecimal amount;
    private BigDecimal taxRate;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private LocalDate invoiceDate;
    private String taxPeriod;
    private Integer deductibleFlag;
    private String verifyStatus;
    private Integer status;
    private String source;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}