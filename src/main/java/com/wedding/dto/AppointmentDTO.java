package com.wedding.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class AppointmentDTO implements Serializable {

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
}
