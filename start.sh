#!/bin/bash

echo "========================================="
echo "Dubbo + Kafka 分布式项目启动脚本"
echo "========================================="

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo "错误: Docker未安装，请先安装Docker"
    exit 1
fi

# 检查Docker Compose是否安装
if ! command -v docker-compose &> /dev/null; then
    echo "错误: Docker Compose未安装，请先安装Docker Compose"
    exit 1
fi

# 检查Maven是否安装
if ! command -v mvn &> /dev/null; then
    echo "警告: Maven未安装，将跳过项目编译"
    echo "请手动安装Maven或使用IDE编译项目"
    SKIP_BUILD=true
fi

echo "1. 启动基础设施 (Zookeeper, Kafka, Kafka UI)..."
docker-compose up -d

echo "等待基础设施启动..."
sleep 10

echo "2. 创建Kafka主题..."
docker exec dubbo-kafka kafka-topics --create --topic order-events --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
docker exec dubbo-kafka kafka-topics --create --topic broadcast-messages --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1

echo "3. 验证Kafka主题..."
docker exec dubbo-kafka kafka-topics --list --bootstrap-server localhost:9092

if [ "$SKIP_BUILD" != "true" ]; then
    echo "4. 编译项目..."
    mvn clean install -DskipTests
    
    if [ $? -ne 0 ]; then
        echo "编译失败，请检查错误信息"
        exit 1
    fi
else
    echo "4. 跳过项目编译 (Maven未安装)"
fi

echo "========================================="
echo "启动完成！"
echo ""
echo "访问地址："
echo "- Kafka UI管理界面: http://localhost:8080"
echo "- H2数据库控制台: http://localhost:8085"
echo "- User Service API: http://localhost:8081"
echo "- Order Service API: http://localhost:8082"
echo ""
echo "启动服务命令："
echo "1. 启动User Service: cd user-service && mvn spring-boot:run"
echo "2. 启动Order Service: cd order-service && mvn spring-boot:run"
echo ""
echo "测试API："
echo "1. 创建订单 (触发Dubbo调用和Kafka消息):"
echo "   curl -X POST http://localhost:8082/api/orders \\"
echo "     -H 'Content-Type: application/json' \\"
echo "     -d '{\"userId\": 1, \"productName\": \"iPhone 15\", \"amount\": 9999, \"quantity\": 1}'"
echo ""
echo "2. 查询用户:"
echo "   curl http://localhost:8081/api/users/1"
echo ""
echo "3. 查询订单:"
echo "   curl http://localhost:8082/api/orders/{orderId}"
echo "========================================="