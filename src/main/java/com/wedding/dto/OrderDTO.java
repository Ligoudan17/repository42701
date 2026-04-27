package com.wedding.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class OrderDTO implements Serializable {

    private Long packageId;
    private Long scheduleId;
    private Long photographerId;
    private LocalDate shootingDate;
    private String shootingLocation;
    private String customerName;
    private String customerPhone;
    private String customerRemark;
    private BigDecimal totalAmount;
}
