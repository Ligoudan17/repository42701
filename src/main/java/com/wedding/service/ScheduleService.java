package com.wedding.service;

import com.wedding.dto.ScheduleQueryDTO;
import com.wedding.entity.Schedule;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleService {

    List<Schedule> getByPhotographerAndDate(Long photographerId, LocalDate date);

    List<Schedule> querySchedules(ScheduleQueryDTO queryDTO);

    boolean bookSchedule(Long scheduleId, Long orderId);

    boolean releaseSchedule(Long scheduleId);

    List<LocalDate> getAvailableDates(Long photographerId, LocalDate startDate, int days);
}
