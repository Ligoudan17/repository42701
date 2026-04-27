package com.wedding.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
public class ScheduleQueryDTO implements Serializable {

    private Long photographerId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
}
