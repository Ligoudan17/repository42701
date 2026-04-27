package com.wedding.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wedding.dto.ScheduleQueryDTO;
import com.wedding.entity.Schedule;
import com.wedding.mapper.ScheduleMapper;
import com.wedding.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private final ScheduleMapper scheduleMapper;

    @Override
    public List<Schedule> getByPhotographerAndDate(Long photographerId, LocalDate date) {
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Schedule::getPhotographerId, photographerId)
                .eq(Schedule::getScheduleDate, date)
                .eq(Schedule::getDeleted, 0)
                .orderByAsc(Schedule::getTimeSlot);
        return scheduleMapper.selectList(wrapper);
    }

    @Override
    public List<Schedule> querySchedules(ScheduleQueryDTO queryDTO) {
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Schedule::getDeleted, 0);

        if (queryDTO.getPhotographerId() != null) {
            wrapper.eq(Schedule::getPhotographerId, queryDTO.getPhotographerId());
        }

        if (queryDTO.getStartDate() != null) {
            wrapper.ge(Schedule::getScheduleDate, queryDTO.getStartDate());
        }

        if (queryDTO.getEndDate() != null) {
            wrapper.le(Schedule::getScheduleDate, queryDTO.getEndDate());
        }

        if (queryDTO.getStatus() != null) {
            wrapper.eq(Schedule::getStatus, queryDTO.getStatus());
        }

        wrapper.orderByAsc(Schedule::getScheduleDate, Schedule::getTimeSlot);
        return scheduleMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean bookSchedule(Long scheduleId, Long orderId) {
        Schedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null || schedule.getStatus() != 0) {
            return false;
        }

        LambdaUpdateWrapper<Schedule> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Schedule::getId, scheduleId)
                .eq(Schedule::getStatus, 0)
                .set(Schedule::getStatus, 1)
                .set(Schedule::getOrderId, orderId);

        return scheduleMapper.update(null, wrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean releaseSchedule(Long scheduleId) {
        LambdaUpdateWrapper<Schedule> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Schedule::getId, scheduleId)
                .in(Schedule::getStatus, 1, 2)
                .set(Schedule::getStatus, 0)
                .set(Schedule::getOrderId, null);

        return scheduleMapper.update(null, wrapper) > 0;
    }

    @Override
    public List<LocalDate> getAvailableDates(Long photographerId, LocalDate startDate, int days) {
        LocalDate endDate = startDate.plusDays(days);

        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Schedule::getPhotographerId, photographerId)
                .ge(Schedule::getScheduleDate, startDate)
                .lt(Schedule::getScheduleDate, endDate)
                .eq(Schedule::getDeleted, 0)
                .orderByAsc(Schedule::getScheduleDate);

        List<Schedule> schedules = scheduleMapper.selectList(wrapper);

        List<LocalDate> allDates = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            allDates.add(startDate.plusDays(i));
        }

        List<LocalDate> fullyBookedDates = schedules.stream()
                .collect(Collectors.groupingBy(Schedule::getScheduleDate))
                .entrySet().stream()
                .filter(entry -> entry.getValue().stream().allMatch(s -> s.getStatus() != 0))
                .map(java.util.Map.Entry::getKey)
                .collect(Collectors.toList());

        allDates.removeAll(fullyBookedDates);
        return allDates;
    }
}
