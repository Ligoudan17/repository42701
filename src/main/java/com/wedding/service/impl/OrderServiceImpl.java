package com.wedding.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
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

import java.math.BigDecimal;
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
        if (userId == null) {
            log.error("创建订单失败：userId为null");
            throw new IllegalArgumentException("用户ID不能为空");
        }
        
        if (StrUtil.isBlank(dto.getCustomerName())) {
            log.error("创建订单失败：客户姓名为空");
            throw new IllegalArgumentException("客户姓名不能为空");
        }
        
        if (StrUtil.isBlank(dto.getCustomerPhone())) {
            log.error("创建订单失败：客户电话为空");
            throw new IllegalArgumentException("客户电话不能为空");
        }
        
        if (dto.getPhotographerId() == null && dto.getPackageId() == null) {
            log.error("创建订单失败：摄影师ID和套餐ID不能同时为空");
            throw new IllegalArgumentException("请选择摄影师或套餐");
        }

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
        order.setPaidAmount(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);

        if (dto.getPackageId() != null) {
            LambdaQueryWrapper<Package> pkgWrapper = new LambdaQueryWrapper<>();
            pkgWrapper.eq(Package::getId, dto.getPackageId())
                    .eq(Package::getDeleted, 0)
                    .eq(Package::getStatus, 1);
            Package pkg = packageMapper.selectOne(pkgWrapper);
            
            if (pkg == null) {
                log.error("创建订单失败：套餐不存在，packageId={}", dto.getPackageId());
                throw new IllegalArgumentException("套餐不存在或已下架");
            }
            
            order.setPackageName(pkg.getName());
            order.setPackagePrice(pkg.getPrice());
            
            if (dto.getTotalAmount() == null) {
                order.setTotalAmount(pkg.getPrice());
            } else {
                if (dto.getTotalAmount().compareTo(BigDecimal.ZERO) < 0) {
                    log.error("创建订单失败：订单金额不能为负数");
                    throw new IllegalArgumentException("订单金额不能为负数");
                }
                order.setTotalAmount(dto.getTotalAmount());
            }
            
            if (order.getPhotographerId() == null) {
                order.setPhotographerId(pkg.getPhotographerId());
            }
        } else {
            if (dto.getTotalAmount() == null || dto.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
                log.error("创建订单失败：订单金额不能为空或无效");
                throw new IllegalArgumentException("请输入有效的订单金额");
            }
            order.setTotalAmount(dto.getTotalAmount());
        }

        orderMapper.insert(order);

        if (dto.getScheduleId() != null) {
            LambdaQueryWrapper<Schedule> scheduleWrapper = new LambdaQueryWrapper<>();
            scheduleWrapper.eq(Schedule::getId, dto.getScheduleId())
                    .eq(Schedule::getDeleted, 0)
                    .eq(Schedule::getStatus, 0);
            Schedule schedule = scheduleMapper.selectOne(scheduleWrapper);
            
            if (schedule == null) {
                log.warn("档期不存在或已被预约，scheduleId={}", dto.getScheduleId());
            } else {
                LambdaUpdateWrapper<Schedule> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(Schedule::getId, dto.getScheduleId())
                        .eq(Schedule::getStatus, 0)
                        .eq(Schedule::getDeleted, 0)
                        .set(Schedule::getStatus, 1)
                        .set(Schedule::getOrderId, order.getId());
                int updated = scheduleMapper.update(null, updateWrapper);
                if (updated <= 0) {
                    log.warn("档期更新失败，可能已被其他订单锁定，scheduleId={}", dto.getScheduleId());
                }
            }
        }

        log.info("创建订单成功，订单编号: {}", order.getOrderNo());
        return order;
    }

    @Override
    public Order getById(Long id) {
        if (id == null) {
            return null;
        }
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getId, id)
                .eq(Order::getDeleted, 0);
        return orderMapper.selectOne(wrapper);
    }

    @Override
    public Order getByOrderNo(String orderNo) {
        if (StrUtil.isBlank(orderNo)) {
            return null;
        }
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo)
                .eq(Order::getDeleted, 0);
        return orderMapper.selectOne(wrapper);
    }

    @Override
    public List<Order> getByUserId(Long userId) {
        if (userId == null) {
            return java.util.Collections.emptyList();
        }
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId)
                .eq(Order::getDeleted, 0)
                .orderByDesc(Order::getCreateTime);
        return orderMapper.selectList(wrapper);
    }

    @Override
    public List<Order> getByPhotographerId(Long photographerId) {
        if (photographerId == null) {
            return java.util.Collections.emptyList();
        }
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getPhotographerId, photographerId)
                .eq(Order::getDeleted, 0)
                .orderByDesc(Order::getCreateTime);
        return orderMapper.selectList(wrapper);
    }

    @Override
    public List<Order> getByStatus(Integer status) {
        if (status == null) {
            return java.util.Collections.emptyList();
        }
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, status)
                .eq(Order::getDeleted, 0)
                .orderByDesc(Order::getCreateTime);
        return orderMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long id, Integer status, String remark) {
        if (id == null || status == null) {
            log.warn("更新订单状态参数无效，id={}, status={}", id, status);
            return false;
        }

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

        int updated = orderMapper.update(null, wrapper);
        if (updated > 0) {
            log.info("订单状态更新成功，orderId={}, status={}", id, status);
            return true;
        } else {
            log.warn("订单状态更新失败，订单可能不存在或已删除，orderId={}", id);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(Long id, String paymentMethod) {
        if (id == null) {
            log.warn("支付订单参数无效，orderId为null");
            return false;
        }

        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getId, id)
                .eq(Order::getDeleted, 0);
        Order order = orderMapper.selectOne(queryWrapper);
        
        if (order == null) {
            log.warn("订单不存在或已删除，orderId={}", id);
            return false;
        }

        if (order.getTotalAmount() == null) {
            log.error("订单金额为空，无法支付，orderId={}", id);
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
            LambdaQueryWrapper<Package> pkgWrapper = new LambdaQueryWrapper<>();
            pkgWrapper.eq(Package::getId, order.getPackageId())
                    .eq(Package::getDeleted, 0);
            Package pkg = packageMapper.selectOne(pkgWrapper);
            
            if (pkg != null) {
                LambdaUpdateWrapper<Package> updatePkgWrapper = new LambdaUpdateWrapper<>();
                updatePkgWrapper.eq(Package::getId, order.getPackageId())
                        .eq(Package::getDeleted, 0)
                        .setSql("order_count = order_count + 1");
                int updated = packageMapper.update(null, updatePkgWrapper);
                if (updated > 0) {
                    log.info("套餐订单计数更新成功，packageId={}", order.getPackageId());
                }
            } else {
                log.warn("套餐不存在，无法更新订单计数，packageId={}", order.getPackageId());
            }
        }

        if (success) {
            log.info("订单支付成功，orderId={}, paymentMethod={}", id, paymentMethod);
        }

        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long id, String reason) {
        if (id == null) {
            log.warn("取消订单参数无效orderId为null");
            return false;
        }

        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getId, id)
                .eq(Order::getDeleted, 0);
        Order order = orderMapper.selectOne(queryWrapper);
        
        if (order == null) {
            log.warn("订单不存在或已删除，orderId={}", id);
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
            LambdaUpdateWrapper<Schedule> scheduleWrapper = new LambdaUpdateWrapper<>();
            scheduleWrapper.eq(Schedule::getId, order.getScheduleId())
                    .eq(Schedule::getOrderId, order.getId())
                    .eq(Schedule::getDeleted, 0)
                    .set(Schedule::getStatus, 0)
                    .set(Schedule::getOrderId, null);
            
            int updated = scheduleMapper.update(null, scheduleWrapper);
            if (updated > 0) {
                log.info("订单取消，档期已释放，scheduleId={}", order.getScheduleId());
            } else {
                log.warn("订单取消时档期释放失败，scheduleId={}", order.getScheduleId());
            }
        }

        if (success) {
            log.info("订单取消成功，orderId={}, reason={}", id, reason);
        }

        return success;
    }
}
