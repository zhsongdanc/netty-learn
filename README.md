# Netty学习项目

这个项目包含两个主要模块：

## 1. 私有协议栈模块 (private-protocol)

基于Netty实现的私有协议栈，包含以下功能：
- 高性能的异步通信能力
- 消息的编码解码能力
- IP白名单认证机制
- 链路的保活探测机制
- 链路的断连重连机制

### 主要组件：
- **Packet**: 数据包定义，包含Header和Body
- **PacketEncoder/PacketDecoder**: 数据包编解码器
- **HandshakeHandler**: 握手机制处理器
- **SessionIdHandler**: 会话ID管理器
- **KeepAliveHandler**: 链路保活处理器
- **NettyServer/NettyClient**: 服务端和客户端

## 2. 消息推送服务模块 (push-service)

基于WebSocket的消息推送系统，包含以下功能：
- WebSocket服务器
- 连接管理
- 全连接推送
- 运营客户端
- 浏览器客户端

### 主要组件：
- **NettyPushServer**: WebSocket推送服务器
- **ChannelManager**: 连接管理器
- **OperationNettyClient**: 运营客户端
- **SimpleHttpServer**: 简单的HTTP服务器，提供Web界面

## 快速开始

### 启动消息推送系统

1. **启动推送服务器和Web界面**：
   ```bash
   ./start-push-server.sh
   ```
   这将启动：
   - WebSocket推送服务器 (端口: 8998)
   - HTTP服务器 (端口: 8080)

2. **打开浏览器**：
   访问 http://localhost:8080，点击"连接服务器"按钮

3. **启动运营客户端**：
   ```bash
   ./start-operation-client.sh
   ```

4. **测试推送功能**：
   - 在运营客户端输入消息并按回车
   - 所有连接的浏览器客户端都会收到推送消息

### 使用说明

#### 浏览器客户端功能：
- 连接/断开服务器
- 发送Ping消息
- 接收推送消息
- 实时显示连接状态

#### 运营客户端功能：
- 连接到推送服务器
- 发送消息给所有连接的浏览器客户端
- 发送Ping消息
- 关闭连接

#### 特殊命令：
- `ping`: 发送ping消息
- `close`: 关闭WebSocket连接
- `quit`: 退出程序

## 项目结构

```
netty-learn/
├── private-protocol/          # 私有协议栈模块
│   ├── src/main/java/
│   │   └── com/example/netty/
│   │       ├── client/        # 客户端
│   │       ├── server/        # 服务端
│   │       ├── handler/       # 处理器
│   │       ├── protocol/      # 协议定义
│   │       └── session/       # 会话管理
│   └── pom.xml
├── push-service/              # 消息推送服务模块
│   ├── src/main/java/
│   │   └── com/example/push/
│   │       ├── NettyPushServer.java
│   │       ├── ChannelManager.java
│   │       ├── OperationNettyClient.java
│   │       └── SimpleHttpServer.java
│   ├── src/main/resources/
│   │   └── webapp/
│   │       └── index.html     # 浏览器客户端页面
│   └── pom.xml
├── start-push-server.sh       # 启动推送服务器脚本
├── start-operation-client.sh  # 启动运营客户端脚本
└── pom.xml                    # 父项目POM
```

## 技术栈

- **Netty 4.1.100.Final**: 网络通信框架
- **Hessian 4.0.66**: 序列化框架
- **Log4j2 2.20.0**: 日志框架
- **Maven**: 项目构建工具
- **Java 8**: 编程语言

## 功能特性

### 私有协议栈特性：
- 自定义协议格式
- 握手认证机制
- 心跳保活机制
- 重连机制
- 重复登录保护
- IP白名单

### 消息推送系统特性：
- WebSocket长连接
- 全连接推送
- 连接管理
- 实时消息推送
- 浏览器兼容
- 运营管理界面

## 开发说明

### 编译项目：
```bash
mvn clean compile
```

### 运行测试：
```bash
mvn test
```

### 打包项目：
```bash
mvn clean package
```

## 注意事项

1. 确保端口8998和8080没有被其他程序占用
2. 浏览器需要支持WebSocket
3. 运营客户端和推送服务器需要在同一台机器上运行
4. 可以通过修改配置文件调整服务器端口和参数

## 扩展功能

可以基于现有代码扩展以下功能：
- 用户认证和授权
- 消息持久化
- 集群部署
- 负载均衡
- 消息队列集成
- 监控和统计