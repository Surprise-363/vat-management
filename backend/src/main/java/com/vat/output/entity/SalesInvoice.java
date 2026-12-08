package com.vat.output.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sales_invoice")
public class SalesInvoice {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String invoiceNo;
    private String invoiceCode;
    private Long policyId;
    private Long orgId;
    private String buyerName;
    private String invoiceType;
    private BigDecimal amount;
    private BigDecimal taxRate;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private String taxPeriod;
    private Integer status;
    private Long originalInvoiceId;
    private String redReason;
    private String taxBureauSerial;
    private LocalDateTime issuedAt;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String policyNo;
    @TableField(exist = false)
    private String orgName;
}