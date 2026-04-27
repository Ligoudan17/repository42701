package com.wedding.controller;

import com.wedding.common.Result;
import com.wedding.dto.OrderDTO;
import com.wedding.entity.Order;
import com.wedding.entity.Package;
import com.wedding.entity.Photographer;
import com.wedding.service.OrderService;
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
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;
    private final PhotographerService photographerService;
    private final PackageService packageService;

    @GetMapping("/create")
    public String createForm(@RequestParam(required = false) Long packageId,
                             @RequestParam(required = false) Long photographerId,
                             @RequestParam(required = false) Long scheduleId,
                             Model model) {
        if (packageId != null) {
            Package pkg = packageService.getPackageDetail(packageId);
            model.addAttribute("pkg", pkg);
            if (pkg != null && pkg.getPhotographerId() != null) {
                Photographer photographer = photographerService.getById(pkg.getPhotographerId());
                model.addAttribute("photographer", photographer);
            }
        } else if (photographerId != null) {
            Photographer photographer = photographerService.getById(photographerId);
            model.addAttribute("photographer", photographer);
            List<Package> packages = packageService.getPackagesByPhotographer(photographerId);
            model.addAttribute("packages", packages);
        }

        if (scheduleId != null) {
            model.addAttribute("scheduleId", scheduleId);
        }

        return "order/create";
    }

    @PostMapping("/create")
    @ResponseBody
    public Result<Order> createOrder(@RequestBody OrderDTO dto,
                                      @RequestParam(required = false) Long userId) {
        try {
            Order order = orderService.createOrder(dto, userId);
            return Result.success(order);
        } catch (Exception e) {
            log.error("创建订单失败", e);
            return Result.error("创建订单失败: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    public String list(@RequestParam(required = false) Long userId,
                       @RequestParam(required = false) Long photographerId,
                       @RequestParam(required = false) Integer status,
                       Model model) {
        List<Order> orders;
        if (userId != null) {
            orders = orderService.getByUserId(userId);
        } else if (photographerId != null) {
            orders = orderService.getByPhotographerId(photographerId);
        } else if (status != null) {
            orders = orderService.getByStatus(status);
        } else {
            orders = orderService.getByStatus(0);
        }

        model.addAttribute("orders", orders);
        model.addAttribute("userId", userId);
        model.addAttribute("photographerId", photographerId);
        model.addAttribute("status", status);

        return "order/list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Order order = orderService.getById(id);
        model.addAttribute("order", order);

        if (order.getPhotographerId() != null) {
            Photographer photographer = photographerService.getById(order.getPhotographerId());
            model.addAttribute("photographer", photographer);
        }

        if (order.getPackageId() != null) {
            Package pkg = packageService.getPackageDetail(order.getPackageId());
            model.addAttribute("pkg", pkg);
        }

        return "order/detail";
    }

    @ResponseBody
    @PostMapping("/api/create")
    public Result<Order> createApi(@RequestBody OrderDTO dto,
                                    @RequestParam(required = false) Long userId) {
        try {
            Order order = orderService.createOrder(dto, userId);
            return Result.success(order);
        } catch (Exception e) {
            log.error("创建订单失败", e);
            return Result.error("创建订单失败: " + e.getMessage());
        }
    }

    @ResponseBody
    @GetMapping("/api/list")
    public Result<List<Order>> listApi(@RequestParam(required = false) Long userId,
                                         @RequestParam(required = false) Long photographerId,
                                         @RequestParam(required = false) Integer status) {
        List<Order> orders;
        if (userId != null) {
            orders = orderService.getByUserId(userId);
        } else if (photographerId != null) {
            orders = orderService.getByPhotographerId(photographerId);
        } else if (status != null) {
            orders = orderService.getByStatus(status);
        } else {
            orders = orderService.getByStatus(0);
        }
        return Result.success(orders);
    }

    @ResponseBody
    @GetMapping("/api/detail/{id}")
    public Result<Order> detailApi(@PathVariable Long id) {
        Order order = orderService.getById(id);
        return Result.success(order);
    }

    @ResponseBody
    @PostMapping("/api/pay/{id}")
    public Result<Boolean> payApi(@PathVariable Long id,
                                   @RequestParam String paymentMethod) {
        boolean success = orderService.payOrder(id, paymentMethod);
        return success ? Result.success(true) : Result.error("支付失败");
    }

    @ResponseBody
    @PostMapping("/api/cancel/{id}")
    public Result<Boolean> cancelApi(@PathVariable Long id,
                                      @RequestParam(required = false) String reason) {
        boolean success = orderService.cancelOrder(id, reason);
        return success ? Result.success(true) : Result.error("取消订单失败");
    }

    @ResponseBody
    @PostMapping("/api/update-status/{id}")
    public Result<Boolean> updateStatusApi(@PathVariable Long id,
                                            @RequestParam Integer status,
                                            @RequestParam(required = false) String remark) {
        boolean success = orderService.updateStatus(id, status, remark);
        return success ? Result.success(true) : Result.error("更新状态失败");
    }
}
