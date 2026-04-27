package com.wedding.controller;

import com.wedding.common.Result;
import com.wedding.dto.ScheduleQueryDTO;
import com.wedding.entity.Photographer;
import com.wedding.entity.Schedule;
import com.wedding.service.PhotographerService;
import com.wedding.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/schedule")
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final PhotographerService photographerService;

    @GetMapping("/list")
    public String list(ScheduleQueryDTO queryDTO, Model model) {
        List<Schedule> schedules = scheduleService.querySchedules(queryDTO);
        List<Photographer> photographers = photographerService.listAll();

        model.addAttribute("schedules", schedules);
        model.addAttribute("photographers", photographers);
        model.addAttribute("query", queryDTO);

        return "schedule/list";
    }

    @GetMapping("/photographer/{photographerId}")
    public String photographerSchedule(@PathVariable Long photographerId,
                                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
                                        Model model) {
        if (date == null) {
            date = LocalDate.now();
        }

        Photographer photographer = photographerService.getById(photographerId);
        List<Schedule> schedules = scheduleService.getByPhotographerAndDate(photographerId, date);
        List<LocalDate> availableDates = scheduleService.getAvailableDates(photographerId, date, 30);

        model.addAttribute("photographer", photographer);
        model.addAttribute("schedules", schedules);
        model.addAttribute("availableDates", availableDates);
        model.addAttribute("selectedDate", date);

        return "schedule/photographer";
    }

    @ResponseBody
    @GetMapping("/api/list")
    public Result<List<Schedule>> listApi(ScheduleQueryDTO queryDTO) {
        List<Schedule> schedules = scheduleService.querySchedules(queryDTO);
        return Result.success(schedules);
    }

    @ResponseBody
    @GetMapping("/api/photographer/{photographerId}")
    public Result<List<Schedule>> getByPhotographerApi(@PathVariable Long photographerId,
                                                         @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<Schedule> schedules = scheduleService.getByPhotographerAndDate(photographerId, date);
        return Result.success(schedules);
    }

    @ResponseBody
    @GetMapping("/api/available-dates")
    public Result<List<LocalDate>> getAvailableDatesApi(@RequestParam Long photographerId,
                                                          @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                                          @RequestParam(defaultValue = "30") Integer days) {
        List<LocalDate> dates = scheduleService.getAvailableDates(photographerId, startDate, days);
        return Result.success(dates);
    }

    @ResponseBody
    @PostMapping("/api/book/{scheduleId}")
    public Result<Boolean> bookScheduleApi(@PathVariable Long scheduleId,
                                            @RequestParam Long orderId) {
        boolean success = scheduleService.bookSchedule(scheduleId, orderId);
        return success ? Result.success(true) : Result.error("档期预约失败");
    }

    @ResponseBody
    @PostMapping("/api/release/{scheduleId}")
    public Result<Boolean> releaseScheduleApi(@PathVariable Long scheduleId) {
        boolean success = scheduleService.releaseSchedule(scheduleId);
        return success ? Result.success(true) : Result.error("档期释放失败");
    }
}
