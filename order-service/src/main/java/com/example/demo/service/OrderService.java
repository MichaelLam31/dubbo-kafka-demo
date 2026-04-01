package com.example.demo.service;

import com.example.demo.api.UserService;
import com.example.demo.event.OrderEvent;
import com.example.demo.model.Order;
import com.example.demo.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 订单服务
 */
@Slf4j
@Service
public class OrderService {
    
    // Dubbo服务引用
    @DubboReference(version = "1.0.0", group = "user-service", check = false)
    private UserService userService;
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    // 模拟订单数据库
    private final Map<String, Order> orderDatabase = new ConcurrentHashMap<>();
    
    public OrderService(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }
    
    /**
     * 创建订单
     * 1. 通过Dubbo调用用户服务验证用户
     * 2. 保存订单
     * 3. 发送Kafka消息
     */
    public Order createOrder(Long userId, String productName, BigDecimal amount, Integer quantity) {
        log.info("开始创建订单：userId={}, product={}, amount={}", userId, productName, amount);
        
        try {
            // 1. 通过Dubbo调用用户服务验证用户
            User user = userService.getUserById(userId);
            log.info("用户验证成功：{}", user.getUsername());
            
            // 2. 创建订单
            String orderId = "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8);
            Order order = new Order(orderId, userId, amount, productName, quantity);
            orderDatabase.put(orderId, order);
            
            log.info("订单创建成功：{}", orderId);
            
            // 3. 发送Kafka消息（订单创建事件）
            OrderEvent orderEvent = new OrderEvent(orderId, userId, "ORDER_CREATED", order);
            String eventMessage = objectMapper.writeValueAsString(orderEvent);
            
            // 发送到订单事件主题
            kafkaTemplate.send("order-events", eventMessage);
            log.info("订单事件已发送到Kafka：{}", orderId);
            
            // 4. 发送广播消息（所有服务都会收到）
            String broadcastMessage = String.format("订单创建广播：订单 %s 已创建，用户 %s，金额 %s", 
                orderId, user.getUsername(), amount);
            kafkaTemplate.send("broadcast-messages", broadcastMessage);
            log.info("广播消息已发送");
            
            return order;
            
        } catch (Exception e) {
            log.error("创建订单失败：userId={}", userId, e);
            throw new RuntimeException("创建订单失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取订单详情
     */
    public Order getOrder(String orderId) {
        Order order = orderDatabase.get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在: " + orderId);
        }
        
        // 通过Dubbo获取用户信息
        try {
            User user = userService.getUserById(order.getUserId());
            log.info("订单 {} 的用户信息：{}", orderId, user.getUsername());
        } catch (Exception e) {
            log.warn("获取用户信息失败：{}", e.getMessage());
        }
        
        return order;
    }
    
    /**
     * 获取所有订单
     */
    public Map<String, Order> getAllOrders() {
        return orderDatabase;
    }
    
    /**
     * 更新订单状态
     */
    public Order updateOrderStatus(String orderId, String status) {
        Order order = orderDatabase.get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在: " + orderId);
        }
        
        order.setStatus(status);
        order.setUpdateTime(new java.util.Date());
        
        // 发送订单状态更新事件
        try {
            OrderEvent orderEvent = new OrderEvent(orderId, order.getUserId(), 
                "ORDER_" + status.toUpperCase(), order);
            String eventMessage = objectMapper.writeValueAsString(orderEvent);
            kafkaTemplate.send("order-events", eventMessage);
            log.info("订单状态更新事件已发送：{} -> {}", orderId, status);
        } catch (Exception e) {
            log.error("发送订单状态更新事件失败", e);
        }
        
        return order;
    }
}