package com.wedding.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wedding.dto.AppointmentDTO;
import com.wedding.entity.Appointment;
import com.wedding.mapper.AppointmentMapper;
import com.wedding.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentMapper appointmentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Appointment createAppointment(AppointmentDTO dto, Long userId) {
        Appointment appointment = new Appointment();
        BeanUtils.copyProperties(dto, appointment);
        appointment.setAppointmentNo("APT" + IdUtil.getSnowflakeNextIdStr());
        appointment.setUserId(userId);
        appointment.setStatus(0);
        appointmentMapper.insert(appointment);
        log.info("创建预约成功，预约编号: {}", appointment.getAppointmentNo());
        return appointment;
    }

    @Override
    public Appointment getById(Long id) {
        return appointmentMapper.selectById(id);
    }

    @Override
    public List<Appointment> getByUserId(Long userId) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getUserId, userId)
                .eq(Appointment::getDeleted, 0)
                .orderByDesc(Appointment::getCreateTime);
        return appointmentMapper.selectList(wrapper);
    }

    @Override
    public List<Appointment> getByStatus(Integer status) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getStatus, status)
                .eq(Appointment::getDeleted, 0)
                .orderByDesc(Appointment::getCreateTime);
        return appointmentMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long id, Integer status, String remark) {
        LambdaUpdateWrapper<Appointment> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Appointment::getId, id)
                .eq(Appointment::getDeleted, 0)
                .set(Appointment::getStatus, status)
                .set(Appointment::getLastContactTime, LocalDateTime.now());
        if (remark != null) {
            wrapper.set(Appointment::getRemark, remark);
        }
        return appointmentMapper.update(null, wrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignTo(Long id, Long serviceUserId) {
        LambdaUpdateWrapper<Appointment> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Appointment::getId, id)
                .eq(Appointment::getDeleted, 0)
                .set(Appointment::getAssignedTo, serviceUserId);
        return appointmentMapper.update(null, wrapper) > 0;
    }
}
