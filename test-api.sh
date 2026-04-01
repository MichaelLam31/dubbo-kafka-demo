#!/bin/bash

echo "========================================="
echo "Dubbo + Kafka 项目API测试脚本"
echo "========================================="

# 测试User Service
echo "1. 测试User Service健康检查..."
curl -s http://localhost:8081/api/users/health
echo ""

echo "2. 查询用户信息..."
curl -s http://localhost:8081/api/users/1 | jq . 2>/dev/null || curl -s http://localhost:8081/api/users/1
echo ""

# 测试Order Service
echo "3. 测试Order Service健康检查..."
curl -s http://localhost:8082/api/orders/health
echo ""

echo "4. 创建订单 (触发Dubbo调用和Kafka消息)..."
ORDER_RESPONSE=$(curl -s -X POST http://localhost:8082/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"userId": 1, "productName": "iPhone 15 Pro", "amount": 9999.99, "quantity": 1}')

echo "订单创建响应:"
echo $ORDER_RESPONSE | jq . 2>/dev/null || echo $ORDER_RESPONSE
echo ""

# 提取订单ID
ORDER_ID=$(echo $ORDER_RESPONSE | grep -o '"orderId":"[^"]*"' | cut -d'"' -f4)
if [ -n "$ORDER_ID" ]; then
    echo "5. 查询刚创建的订单 (ID: $ORDER_ID)..."
    sleep 2
    curl -s http://localhost:8082/api/orders/$ORDER_ID | jq . 2>/dev/null || curl -s http://localhost:8082/api/orders/$ORDER_ID
    echo ""
    
    echo "6. 查询所有订单..."
    curl -s http://localhost:8082/api/orders | jq . 2>/dev/null || curl -s http://localhost:8082/api/orders
    echo ""
fi

echo "7. 测试Dubbo调用..."
curl -s http://localhost:8082/api/orders/test-dubbo/1
echo ""

echo "========================================="
echo "测试完成！"
echo ""
echo "查看Kafka消息："
echo "1. 访问Kafka UI: http://localhost:8080"
echo "2. 查看 'order-events' 和 'broadcast-messages' 主题"
echo ""
echo "查看日志确认："
echo "- User Service应该收到Dubbo调用和Kafka消息"
echo "- Order Service应该成功发送Kafka消息"
echo "========================================="