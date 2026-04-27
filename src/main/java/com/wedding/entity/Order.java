package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.wedding.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("`order`")
public class Order extends BaseEntity {

    private String orderNo;

    private Long userId;

    private Long photographerId;

    private Long packageId;

    private Long scheduleId;

    private String packageName;

    private BigDecimal packagePrice;

    private BigDecimal totalAmount;

    private BigDecimal paidAmount;

    private BigDecimal discountAmount;

    private String paymentMethod;

    private LocalDateTime paymentTime;

    private Integer status;

    private LocalDate shootingDate;

    private String shootingLocation;

    private String customerName;

    private String customerPhone;

    private String customerRemark;

    private String adminRemark;

    private LocalDateTime confirmTime;

    private LocalDateTime completeTime;

    private LocalDateTime cancelTime;

    private String cancelReason;

    private Integer rating;

    private String comment;
}
