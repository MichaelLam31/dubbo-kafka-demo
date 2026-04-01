package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@EnableKafka
@SpringBootApplication
public class OrderServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
        System.out.println("=========================================");
        System.out.println("Order Service 启动成功！");
        System.out.println("Dubbo Consumer 已就绪");
        System.out.println("HTTP API 端口: 8082");
        System.out.println("注册中心: Zookeeper localhost:2181");
        System.out.println("Kafka Producer: localhost:9092");
        System.out.println("=========================================");
        System.out.println("可用API:");
        System.out.println("POST /api/orders - 创建订单（触发Dubbo调用和Kafka消息）");
        System.out.println("GET  /api/orders/{orderId} - 查询订单");
        System.out.println("GET  /api/orders - 查询所有订单");
        System.out.println("=========================================");
    }
}