# Netty私有协议栈实现

这是一个基于Netty 4.1.100.Final和JDK8实现的私有协议栈，支持握手、心跳、会话管理等功能。

## 功能特性

- **高性能异步通信**: 基于Netty NIO TCP协议栈
- **消息编解码**: 支持自定义协议的消息编码和解码
- **IP白名单认证**: 提供IP白名单机制
- **链路保活探测**: 实现Ping-Pong心跳机制
- **断连重连**: 支持自动重连机制
- **重复登录保护**: 防止重复握手

## 协议格式

### 消息头(Header)
- `crc` (4字节): 校验码，包含魔数和版本信息
- `packetSize` (4字节): 整个消息的长度
- `sessionId` (8字节): 会话ID
- `type` (1字节): 消息类型
- `level` (1字节): 消息重要级别
- `extendHeadersSize` (4字节): 扩展头长度
- `extendHeaders` (变长): 扩展头内容
- `bodySize` (4字节): 消息体长度
- `bodyClazzSize` (4字节): 消息体类名长度
- `bodyClazz` (变长): 消息体类名
- `body` (变长): 消息体内容

### 消息类型
- `1`: 握手请求
- `2`: 握手响应
- `3`: 心跳Ping
- `4`: 心跳Pong

## 项目结构

```
src/main/java/com/example/netty/
├── protocol/          # 协议相关类
│   ├── Packet.java    # 数据包定义
│   ├── PacketEncoder.java  # 编码器
│   ├── PacketDecoder.java  # 解码器
│   ├── SerializeUtils.java # 序列化工具
│   └── ...           # 其他协议类
├── session/           # 会话管理
│   ├── SessionManager.java
│   ├── SessionIdGenerator.java
│   └── WhiteListManager.java
├── handler/           # 处理器
│   ├── SessionIdHandler.java
│   ├── HandshakeHandler.java
│   └── KeepAliveHandler.java
├── client/            # 客户端
│   └── NettyClient.java
├── server/            # 服务端
│   └── NettyServer.java
├── ServerMain.java    # 服务端启动类
└── ClientMain.java    # 客户端启动类
```

## 使用方法

### 1. 启动服务端

```bash
java -cp target/classes com.example.netty.ServerMain
```

### 2. 启动客户端

```bash
java -cp target/classes com.example.netty.ClientMain
```

### 3. 运行测试

```bash
mvn test
```

## 配置说明

### 白名单配置
在`WhiteListManager`中可以配置允许连接的IP地址：
```java
whiteList.add("127.0.0.1");
whiteList.add("localhost");
```

### 心跳配置
在`KeepAliveHandler`中可以配置心跳参数：
- `KEEP_ALIVE_CHECK_INTERNAL`: 心跳检查间隔(默认10分钟)
- `KEEP_ALIVE_TIMEOUT`: 心跳超时时间(默认1小时)
- `KEEP_ALIVE_PING_RETRY_TIMES`: 心跳重试次数(默认3次)

### 握手超时配置
在`HandshakeHandler`中可以配置握手超时时间：
- `HANDSHAKE_REQUEST_TIMEOUT_THRESHOLD`: 握手请求超时时间(默认1分钟)

## 通信流程

1. **建立连接**: 客户端发起TCP连接
2. **握手**: 客户端发送握手请求，服务端验证IP白名单和重复登录
3. **会话建立**: 握手成功后建立会话
4. **心跳保活**: 定期发送心跳包维持连接
5. **业务通信**: 在会话建立后可以进行业务消息通信
6. **断连重连**: 连接断开后客户端自动重连

## 依赖版本

- JDK: 1.8
- Netty: 4.1.100.Final
- Hessian: 4.0.66
- Log4j2: 2.20.0

## 注意事项

1. 确保客户端IP在白名单中，否则握手会失败
2. 心跳机制会定期检查连接状态，超时会自动关闭连接
3. 客户端支持自动重连，服务端不支持
4. 协议使用Hessian进行序列化，确保消息体类实现Serializable接口
