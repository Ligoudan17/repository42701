package com.wedding.service;

import com.wedding.dto.OrderDTO;
import com.wedding.entity.Order;

import java.util.List;

public interface OrderService {

    Order createOrder(OrderDTO dto, Long userId);

    Order getById(Long id);

    Order getByOrderNo(String orderNo);

    List<Order> getByUserId(Long userId);

    List<Order> getByPhotographerId(Long photographerId);

    List<Order> getByStatus(Integer status);

    boolean updateStatus(Long id, Integer status, String remark);

    boolean payOrder(Long id, String paymentMethod);

    boolean cancelOrder(Long id, String reason);
}
