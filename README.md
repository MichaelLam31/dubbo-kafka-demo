# Dubbo + Kafka 分布式Java项目

## 项目概述
这是一个基于Dubbo和Kafka的分布式Java项目，包含两个服务：
1. **user-service** - 用户服务（Dubbo服务提供者）
2. **order-service** - 订单服务（Dubbo服务消费者 + Kafka消息生产者/消费者）

## 技术栈
- **Spring Boot 3.x**
- **Apache Dubbo 3.x** - RPC框架
- **Apache Kafka** - 消息队列
- **Zookeeper** - 服务注册中心（Dubbo注册中心）
- **Maven** - 项目构建工具

## 项目结构
```
dubbo-kafka-demo/
├── common-api/           # 公共接口模块（Dubbo接口定义）
├── user-service/        # 用户服务（Dubbo Provider）
├── order-service/       # 订单服务（Dubbo Consumer + Kafka）
├── docker-compose.yml   # Docker编排文件
└── README.md
```

## 功能说明
1. **Dubbo RPC调用**：order-service通过Dubbo调用user-service的用户查询接口
2. **Kafka消息**：
   - order-service创建订单时发送消息到Kafka
   - user-service消费订单消息进行用户积分更新
   - 消息广播：多个服务可以同时消费同一消息

## 快速启动
1. 启动基础设施：`docker-compose up -d`
2. 编译项目：`mvn clean install`
3. 启动user-service：`cd user-service && mvn spring-boot:run`
4. 启动order-service：`cd order-service && mvn spring-boot:run`

## API示例
- GET /user/{id} - 查询用户信息（Dubbo调用）
- POST /order - 创建订单（触发Dubbo调用和Kafka消息）