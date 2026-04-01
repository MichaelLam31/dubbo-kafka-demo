package com.example.demo.model;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单实体类
 */
@Data
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String orderId;
    private Long userId;
    private BigDecimal amount;
    private String status; // CREATED, PAID, COMPLETED, CANCELLED
    private Date createTime;
    private Date updateTime;
    private String productName;
    private Integer quantity;
    
    public Order() {}
    
    public Order(String orderId, Long userId, BigDecimal amount, String productName, Integer quantity) {
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.productName = productName;
        this.quantity = quantity;
        this.status = "CREATED";
        this.createTime = new Date();
    }
}