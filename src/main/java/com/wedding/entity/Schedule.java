package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.wedding.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("schedule")
public class Schedule extends BaseEntity {

    private Long photographerId;

    private LocalDate scheduleDate;

    private String timeSlot;

    private Integer status;

    private Long orderId;

    private BigDecimal priceAdjustment;

    private String remark;
}
