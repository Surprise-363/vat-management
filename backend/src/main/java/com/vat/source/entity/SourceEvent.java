package com.vat.source.entity;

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
@TableName("src_event")
public class SourceEvent {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String sourceSystem;
    private String eventType;
    private String sourceEventId;
    private String businessNo;
    private String policyNo;
    private Long orgId;
    private String partyName;
    private String productName;
    private String insuranceType;
    private String category;
    private BigDecimal amount;
    private BigDecimal taxRate;
    private BigDecimal taxAmount;
    private LocalDate eventDate;
    private String taxPeriod;
    private String payloadJson;
    private String batchNo;
    private String status;
    private String errorMsg;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}