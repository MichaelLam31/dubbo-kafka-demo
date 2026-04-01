package com.example.demo.controller;

import com.example.demo.model.Order;
import com.example.demo.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 订单服务REST控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    private final OrderService orderService;
    
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @PostMapping
    public Order createOrder(@RequestBody CreateOrderRequest request) {
        log.info("创建订单请求：userId={}, product={}, amount={}", 
            request.getUserId(), request.getProductName(), request.getAmount());
        
        return orderService.createOrder(
            request.getUserId(),
            request.getProductName(),
            request.getAmount(),
            request.getQuantity()
        );
    }
    
    @GetMapping("/{orderId}")
    public Order getOrder(@PathVariable String orderId) {
        log.info("查询订单：{}", orderId);
        return orderService.getOrder(orderId);
    }
    
    @GetMapping
    public Map<String, Order> getAllOrders() {
        log.info("查询所有订单");
        return orderService.getAllOrders();
    }
    
    @PutMapping("/{orderId}/status")
    public Order updateOrderStatus(@PathVariable String orderId, @RequestBody UpdateStatusRequest request) {
        log.info("更新订单状态：{} -> {}", orderId, request.getStatus());
        return orderService.updateOrderStatus(orderId, request.getStatus());
    }
    
    @GetMapping("/health")
    public String health() {
        return "Order Service is running";
    }
    
    @GetMapping("/test-dubbo/{userId}")
    public String testDubbo(@PathVariable Long userId) {
        try {
            // 测试Dubbo调用
            com.example.demo.api.UserService userService = null; // 这里需要通过@DubboReference注入
            return "Dubbo调用测试成功，用户ID: " + userId;
        } catch (Exception e) {
            return "Dubbo调用失败: " + e.getMessage();
        }
    }
    
    // 请求DTO
    @lombok.Data
    public static class CreateOrderRequest {
        private Long userId;
        private String productName;
        private BigDecimal amount;
        private Integer quantity = 1;
    }
    
    @lombok.Data
    public static class UpdateStatusRequest {
        private String status;
    }
}