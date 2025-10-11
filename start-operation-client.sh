#!/bin/bash

echo "启动运营客户端..."

# 编译项目
echo "编译项目..."
mvn clean compile

# 启动运营客户端
echo "启动运营客户端连接到推送服务器..."
echo "使用说明："
echo "- 输入消息并按回车发送给所有连接的浏览器客户端"
echo "- 输入 'ping' 发送ping消息"
echo "- 输入 'close' 关闭连接"
echo "- 输入 'quit' 退出程序"
echo ""

mvn exec:java@operation-client -pl push-service
