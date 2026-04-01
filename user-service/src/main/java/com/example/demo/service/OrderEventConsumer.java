package com.example.demo.service;

import com.example.demo.event.OrderEvent;
import com.example.demo.model.Order;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Kafka消费者：监听订单事件
 */
@Slf4j
@Service
public class OrderEventConsumer {
    
    private final UserServiceImpl userService;
    private final ObjectMapper objectMapper;
    
    public OrderEventConsumer(UserServiceImpl userService, ObjectMapper objectMapper) {
        this.userService = userService;
        this.objectMapper = objectMapper;
    }
    
    /**
     * 监听订单创建事件
     * 当订单创建时，给用户增加积分
     */
    @KafkaListener(topics = "order-events", groupId = "user-service-group")
    public void consumeOrderCreatedEvent(String message) {
        try {
            OrderEvent event = objectMapper.readValue(message, OrderEvent.class);
            
            if ("ORDER_CREATED".equals(event.getEventType())) {
                log.info("收到订单创建事件：{}", event.getOrderId());
                
                // 解析订单数据
                Order order = objectMapper.convertValue(event.getPayload(), Order.class);
                
                // 根据订单金额计算积分（每10元增加1积分）
                int points = order.getAmount().divideToIntegralValue(new java.math.BigDecimal("10")).intValue();
                if (points > 0) {
                    // 调用Dubbo服务更新用户积分
                    userService.updateUserPoints(order.getUserId(), points);
                    log.info("为用户 {} 增加 {} 积分", order.getUserId(), points);
                }
            } else if ("ORDER_COMPLETED".equals(event.getEventType())) {
                log.info("收到订单完成事件：{}", event.getOrderId());
                // 可以处理其他类型的事件
            }
            
        } catch (Exception e) {
            log.error("处理订单事件失败: {}", message, e);
        }
    }
    
    /**
     * 监听广播消息（所有服务都会收到）
     */
    @KafkaListener(topics = "broadcast-messages", groupId = "broadcast-group")
    public void consumeBroadcastMessage(String message) {
        log.info("收到广播消息：{}", message);
        // 这里可以处理系统广播消息，如配置更新、系统通知等
    }
}