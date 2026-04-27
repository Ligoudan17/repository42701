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
@TableName("appointment")
public class Appointment extends BaseEntity {

    private String appointmentNo;

    private Long userId;

    private Long photographerId;

    private Long packageId;

    private Long scheduleId;

    private String contactName;

    private String contactPhone;

    private LocalDate preferredDate;

    private String preferredStyle;

    private BigDecimal budgetMin;

    private BigDecimal budgetMax;

    private String requirements;

    private Integer status;

    private Long assignedTo;

    private LocalDateTime lastContactTime;

    private LocalDateTime nextContactTime;

    private Long orderId;

    private String remark;
}
