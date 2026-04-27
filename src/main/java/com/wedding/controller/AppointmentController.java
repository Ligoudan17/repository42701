package com.wedding.controller;

import com.wedding.common.Result;
import com.wedding.dto.AppointmentDTO;
import com.wedding.entity.Appointment;
import com.wedding.entity.Package;
import com.wedding.entity.Photographer;
import com.wedding.service.AppointmentService;
import com.wedding.service.DictionaryService;
import com.wedding.service.PackageService;
import com.wedding.service.PhotographerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/appointment")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PhotographerService photographerService;
    private final PackageService packageService;
    private final DictionaryService dictionaryService;

    @GetMapping("/create")
    public String createForm(@RequestParam(required = false) Long photographerId,
                             @RequestParam(required = false) Long packageId,
                             Model model) {
        List<Photographer> photographers = photographerService.listAll();
        model.addAttribute("photographers", photographers);
        model.addAttribute("styles", dictionaryService.getAllStyles());

        if (photographerId != null) {
            Photographer photographer = photographerService.getById(photographerId);
            model.addAttribute("selectedPhotographer", photographer);

            List<Package> packages = packageService.getPackagesByPhotographer(photographerId);
            model.addAttribute("packages", packages);
        }

        if (packageId != null) {
            Package pkg = packageService.getPackageDetail(packageId);
            if (pkg != null) {
                model.addAttribute("selectedPackage", pkg);
            }
        }

        return "appointment/create";
    }

    @PostMapping("/create")
    @ResponseBody
    public Result<Appointment> createAppointment(@RequestBody AppointmentDTO dto,
                                                  @RequestParam(required = false) Long userId) {
        try {
            Appointment appointment = appointmentService.createAppointment(dto, userId);
            return Result.success(appointment);
        } catch (Exception e) {
            log.error("创建预约失败", e);
            return Result.error("创建预约失败: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    public String list(@RequestParam(required = false) Long userId,
                       @RequestParam(required = false) Integer status,
                       Model model) {
        List<Appointment> appointments;
        if (userId != null) {
            appointments = appointmentService.getByUserId(userId);
        } else if (status != null) {
            appointments = appointmentService.getByStatus(status);
        } else {
            appointments = appointmentService.getByStatus(0);
        }

        model.addAttribute("appointments", appointments);
        model.addAttribute("status", status);
        model.addAttribute("userId", userId);

        return "appointment/list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Appointment appointment = appointmentService.getById(id);
        model.addAttribute("appointment", appointment);

        if (appointment.getPhotographerId() != null) {
            Photographer photographer = photographerService.getById(appointment.getPhotographerId());
            model.addAttribute("photographer", photographer);
        }

        if (appointment.getPackageId() != null) {
            Package pkg = packageService.getPackageDetail(appointment.getPackageId());
            model.addAttribute("pkg", pkg);
        }

        return "appointment/detail";
    }

    @ResponseBody
    @PostMapping("/api/create")
    public Result<Appointment> createApi(@RequestBody AppointmentDTO dto,
                                          @RequestParam(required = false) Long userId) {
        try {
            Appointment appointment = appointmentService.createAppointment(dto, userId);
            return Result.success(appointment);
        } catch (Exception e) {
            log.error("创建预约失败", e);
            return Result.error("创建预约失败: " + e.getMessage());
        }
    }

    @ResponseBody
    @GetMapping("/api/list")
    public Result<List<Appointment>> listApi(@RequestParam(required = false) Long userId,
                                               @RequestParam(required = false) Integer status) {
        List<Appointment> appointments;
        if (userId != null) {
            appointments = appointmentService.getByUserId(userId);
        } else if (status != null) {
            appointments = appointmentService.getByStatus(status);
        } else {
            appointments = appointmentService.getByStatus(0);
        }
        return Result.success(appointments);
    }

    @ResponseBody
    @GetMapping("/api/detail/{id}")
    public Result<Appointment> detailApi(@PathVariable Long id) {
        Appointment appointment = appointmentService.getById(id);
        return Result.success(appointment);
    }

    @ResponseBody
    @PostMapping("/api/update-status/{id}")
    public Result<Boolean> updateStatusApi(@PathVariable Long id,
                                            @RequestParam Integer status,
                                            @RequestParam(required = false) String remark) {
        boolean success = appointmentService.updateStatus(id, status, remark);
        return success ? Result.success(true) : Result.error("更新状态失败");
    }
}
