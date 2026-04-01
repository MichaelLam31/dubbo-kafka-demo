# 项目结构说明

## 整体架构
```
dubbo-kafka-demo/
├── common-api/                    # 公共接口模块
│   ├── src/main/java/com/example/demo/
│   │   ├── api/UserService.java          # Dubbo服务接口
│   │   ├── model/                        # 数据模型
│   │   │   ├── User.java
│   │   │   └── Order.java
│   │   └── event/OrderEvent.java         # Kafka消息事件
│   └── pom.xml
│
├── user-service/                  # 用户服务 (Dubbo Provider)
│   ├── src/main/java/com/example/demo/
│   │   ├── UserServiceApplication.java   # 应用主类
│   │   ├── controller/UserController.java # REST API
│   │   ├── service/
│   │   │   ├── UserServiceImpl.java      # Dubbo服务实现
│   │   │   └── OrderEventConsumer.java   # Kafka消费者
│   │   └── config/DubboConfig.java       # Dubbo配置
│   ├── src/main/resources/application.yml
│   └── pom.xml
│
├── order-service/                 # 订单服务 (Dubbo Consumer)
│   ├── src/main/java/com/example/demo/
│   │   ├── OrderServiceApplication.java  # 应用主类
│   │   ├── controller/OrderController.java # REST API
│   │   ├── service/OrderService.java     # 业务服务
│   │   └── config/
│   ├── src/main/resources/application.yml
│   └── pom.xml
│
├── docker-compose.yml             # 基础设施编排
├── start.sh                       # 启动脚本
├── test-api.sh                    # API测试脚本
├── README.md                      # 项目说明
└── pom.xml                        # 父POM
```

## 通信流程

### 1. Dubbo RPC调用流程
```
Order Service (Consumer) → Dubbo → User Service (Provider)
      ↓                           ↓
  8082端口                      8081端口
  调用用户服务                   提供用户服务
```

### 2. Kafka消息流程
```
Order Service (Producer) → Kafka → User Service (Consumer)
      ↓                           ↓
  发送订单事件                   消费订单事件
  发送广播消息                   消费广播消息
```

### 3. 完整业务场景
```
1. 用户通过Order Service创建订单
2. Order Service通过Dubbo调用User Service验证用户
3. Order Service保存订单并发送Kafka消息
4. User Service消费Kafka消息，更新用户积分
5. 两个服务同时接收广播消息
```

## 端口说明
- **8080**: Kafka UI管理界面
- **8081**: User Service REST API
- **8082**: Order Service REST API
- **8085**: H2数据库控制台
- **2181**: Zookeeper (Dubbo注册中心)
- **9092**: Kafka
- **20880**: Dubbo服务端口 (User Service)

## 技术栈版本
- Java 17
- Spring Boot 3.2.0
- Apache Dubbo 3.2.10
- Apache Kafka 7.4.0
- Zookeeper 3.8
- Maven 3.6+

## 扩展建议
1. 添加数据库持久化 (MySQL/PostgreSQL)
2. 添加Redis缓存
3. 添加Spring Cloud Gateway作为API网关
4. 添加分布式事务 (Seata)
5. 添加监控 (Prometheus + Grafana)
6. 添加日志中心 (ELK)