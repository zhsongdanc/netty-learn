#!/bin/bash

echo "启动Netty WebSocket推送服务器..."

# 编译项目
echo "编译项目..."
mvn clean compile

# 启动推送服务器
echo "启动推送服务器 (端口: 8998)..."
mvn exec:java@push-server -pl push-service &
PUSH_SERVER_PID=$!

# 等待一下让服务器启动
sleep 3

# 启动HTTP服务器
echo "启动HTTP服务器 (端口: 8080)..."
mvn exec:java@http-server -pl push-service &
HTTP_SERVER_PID=$!

# 等待一下让服务器启动
sleep 3

echo ""
echo "=========================================="
echo "服务器启动完成！"
echo "=========================================="
echo "推送服务器: ws://localhost:8998/push"
echo "Web界面: http://localhost:8080"
echo "=========================================="
echo ""
echo "使用说明："
echo "1. 打开浏览器访问 http://localhost:8080"
echo "2. 点击'连接服务器'按钮"
echo "3. 在另一个终端运行运营客户端:"
echo "   mvn exec:java@operation-client -pl push-service"
echo "4. 在运营客户端输入消息，所有连接的浏览器都会收到推送"
echo ""
echo "按 Ctrl+C 停止所有服务"
echo ""

# 清理函数
cleanup() {
    echo ""
    echo "正在停止服务器..."
    kill $PUSH_SERVER_PID 2>/dev/null
    kill $HTTP_SERVER_PID 2>/dev/null
    echo "服务器已停止"
    exit 0
}

# 捕获中断信号
trap cleanup SIGINT SIGTERM

# 等待用户中断
wait
