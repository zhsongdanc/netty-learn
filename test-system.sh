#!/bin/bash

echo "=========================================="
echo "Netty消息推送系统测试"
echo "=========================================="

echo "1. 检查推送服务器 (端口 8998)..."
if lsof -i :8998 > /dev/null 2>&1; then
    echo "✓ 推送服务器正在运行"
else
    echo "✗ 推送服务器未运行"
    exit 1
fi

echo ""
echo "2. 检查HTTP服务器 (端口 8020)..."
if lsof -i :8020 > /dev/null 2>&1; then
    echo "✓ HTTP服务器正在运行"
else
    echo "✗ HTTP服务器未运行"
    exit 1
fi

echo ""
echo "3. 测试HTTP服务器响应..."
if curl -s -o /dev/null -w "%{http_code}" http://localhost:8020 | grep -q "200"; then
    echo "✓ HTTP服务器响应正常"
else
    echo "✗ HTTP服务器响应异常"
    exit 1
fi

echo ""
echo "4. 测试推送服务器响应..."
if curl -s -o /dev/null -w "%{http_code}" http://localhost:8998 | grep -q "400"; then
    echo "✓ 推送服务器响应正常 (400是预期的，因为需要WebSocket握手)"
else
    echo "✗ 推送服务器响应异常"
    exit 1
fi

echo ""
echo "=========================================="
echo "系统测试完成！"
echo "=========================================="
echo ""
echo "现在您可以："
echo "1. 打开浏览器访问: http://localhost:8020"
echo "2. 点击'连接服务器'按钮连接到推送服务器"
echo "3. 在另一个终端运行运营客户端:"
echo "   mvn exec:java@operation-client -pl push-service"
echo "4. 在运营客户端输入消息，所有连接的浏览器都会收到推送"
echo ""
echo "按 Ctrl+C 停止所有服务"
