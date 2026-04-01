package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@EnableKafka
@SpringBootApplication
public class UserServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
        System.out.println("=========================================");
        System.out.println("User Service 启动成功！");
        System.out.println("Dubbo Provider 端口: 20880");
        System.out.println("HTTP API 端口: 8081");
        System.out.println("注册中心: Zookeeper localhost:2181");
        System.out.println("Kafka: localhost:9092");
        System.out.println("=========================================");
    }
}