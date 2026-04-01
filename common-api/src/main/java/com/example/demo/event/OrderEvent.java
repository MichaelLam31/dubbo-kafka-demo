package com.example.demo.event;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 订单事件（Kafka消息）
 */
@Data
public class OrderEvent implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String eventId;
    private String orderId;
    private Long userId;
    private String eventType; // ORDER_CREATED, ORDER_PAID, ORDER_COMPLETED
    private Date eventTime;
    private Object payload; // 事件数据
    
    public OrderEvent() {}
    
    public OrderEvent(String orderId, Long userId, String eventType, Object payload) {
        this.eventId = java.util.UUID.randomUUID().toString();
        this.orderId = orderId;
        this.userId = userId;
        this.eventType = eventType;
        this.eventTime = new Date();
        this.payload = payload;
    }
}