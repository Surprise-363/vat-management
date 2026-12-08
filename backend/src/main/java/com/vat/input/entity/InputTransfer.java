package com.vat.input.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("input_transfer")
public class InputTransfer {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String taxPeriod;
    private String source;
    private String sourceBillNo;
    private Long inputInvoiceId;
    private String invoiceNo;
    private String reasonCode;
    private String reasonName;
    private BigDecimal transferAmount;
    private BigDecimal exemptSales;
    private BigDecimal totalSales;
    private BigDecimal undividedInputTax;
    private BigDecimal ratio;
    private Integer status;
    private String externalId;
    private String idempotencyKey;
    private Integer version;
    private String errorMsg;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}