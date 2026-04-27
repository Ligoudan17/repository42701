package com.wedding.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wedding.dto.OrderDTO;
import com.wedding.entity.Order;
import com.wedding.entity.Package;
import com.wedding.entity.Photographer;
import com.wedding.entity.Schedule;
import com.wedding.mapper.OrderMapper;
import com.wedding.mapper.PackageMapper;
import com.wedding.mapper.PhotographerMapper;
import com.wedding.mapper.ScheduleMapper;
import com.wedding.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final PackageMapper packageMapper;
    private final PhotographerMapper photographerMapper;
    private final ScheduleMapper scheduleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(OrderDTO dto, Long userId) {
        Order order = new Order();
        order.setOrderNo("ORD" + IdUtil.getSnowflakeNextIdStr());
        order.setUserId(userId);
        order.setPhotographerId(dto.getPhotographerId());
        order.setPackageId(dto.getPackageId());
        order.setScheduleId(dto.getScheduleId());
        order.setShootingDate(dto.getShootingDate());
        order.setShootingLocation(dto.getShootingLocation());
        order.setCustomerName(dto.getCustomerName());
        order.setCustomerPhone(dto.getCustomerPhone());
        order.setCustomerRemark(dto.getCustomerRemark());
        order.setStatus(0);

        if (dto.getPackageId() != null) {
            Package pkg = packageMapper.selectById(dto.getPackageId());
            if (pkg != null) {
                order.setPackageName(pkg.getName());
                order.setPackagePrice(pkg.getPrice());
                if (dto.getTotalAmount() == null) {
                    order.setTotalAmount(pkg.getPrice());
                } else {
                    order.setTotalAmount(dto.getTotalAmount());
                }
                order.setPaidAmount(java.math.BigDecimal.ZERO);
                order.setDiscountAmount(java.math.BigDecimal.ZERO);
            }
        }

        orderMapper.insert(order);

        if (dto.getScheduleId() != null) {
            Schedule schedule = scheduleMapper.selectById(dto.getScheduleId());
            if (schedule != null && schedule.getStatus() == 0) {
                schedule.setStatus(1);
                schedule.setOrderId(order.getId());
                scheduleMapper.updateById(schedule);
            }
        }

        log.info("创建订单成功，订单编号: {}", order.getOrderNo());
        return order;
    }

    @Override
    public Order getById(Long id) {
        return orderMapper.selectById(id);
    }

    @Override
    public Order getByOrderNo(String orderNo) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo)
                .eq(Order::getDeleted, 0);
        return orderMapper.selectOne(wrapper);
    }

    @Override
    public List<Order> getByUserId(Long userId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId)
                .eq(Order::getDeleted, 0)
                .orderByDesc(Order::getCreateTime);
        return orderMapper.selectList(wrapper);
    }

    @Override
    public List<Order> getByPhotographerId(Long photographerId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getPhotographerId, photographerId)
                .eq(Order::getDeleted, 0)
                .orderByDesc(Order::getCreateTime);
        return orderMapper.selectList(wrapper);
    }

    @Override
    public List<Order> getByStatus(Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, status)
                .eq(Order::getDeleted, 0)
                .orderByDesc(Order::getCreateTime);
        return orderMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long id, Integer status, String remark) {
        LambdaUpdateWrapper<Order> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Order::getId, id)
                .eq(Order::getDeleted, 0)
                .set(Order::getStatus, status);

        if (status == 1) {
            wrapper.set(Order::getConfirmTime, LocalDateTime.now());
        } else if (status == 5) {
            wrapper.set(Order::getCompleteTime, LocalDateTime.now());
        }

        if (remark != null) {
            wrapper.set(Order::getAdminRemark, remark);
        }

        return orderMapper.update(null, wrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(Long id, String paymentMethod) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return false;
        }

        LambdaUpdateWrapper<Order> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Order::getId, id)
                .eq(Order::getDeleted, 0)
                .set(Order::getPaidAmount, order.getTotalAmount())
                .set(Order::getPaymentMethod, paymentMethod)
                .set(Order::getPaymentTime, LocalDateTime.now())
                .set(Order::getStatus, 1);

        boolean success = orderMapper.update(null, wrapper) > 0;

        if (success && order.getPackageId() != null) {
            Package pkg = packageMapper.selectById(order.getPackageId());
            if (pkg != null) {
                pkg.setOrderCount(pkg.getOrderCount() + 1);
                packageMapper.updateById(pkg);
            }
        }

        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long id, String reason) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return false;
        }

        LambdaUpdateWrapper<Order> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Order::getId, id)
                .eq(Order::getDeleted, 0)
                .set(Order::getStatus, 6)
                .set(Order::getCancelTime, LocalDateTime.now())
                .set(Order::getCancelReason, reason);

        boolean success = orderMapper.update(null, wrapper) > 0;

        if (success && order.getScheduleId() != null) {
            Schedule schedule = scheduleMapper.selectById(order.getScheduleId());
            if (schedule != null) {
                schedule.setStatus(0);
                schedule.setOrderId(null);
                scheduleMapper.updateById(schedule);
            }
        }

        return success;
    }
}
