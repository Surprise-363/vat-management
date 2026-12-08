package com.vat.source.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("invoice_request")
public class InvoiceRequest {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String requestNo;
    private String requestType;
    private String sourceSystem;
    private String sourceEventId;
    private Long policyId;
    private Long orgId;
    private String buyerName;
    private BigDecimal amount;
    private BigDecimal taxRate;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private String taxPeriod;
    private String status;
    private Long invoiceId;
    private String errorMsg;
    private Integer retryCount;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}