package com.wedding.service;

import com.wedding.dto.AppointmentDTO;
import com.wedding.entity.Appointment;

import java.util.List;

public interface AppointmentService {

    Appointment createAppointment(AppointmentDTO dto, Long userId);

    Appointment getById(Long id);

    List<Appointment> getByUserId(Long userId);

    List<Appointment> getByStatus(Integer status);

    boolean updateStatus(Long id, Integer status, String remark);

    boolean assignTo(Long id, Long serviceUserId);
}
