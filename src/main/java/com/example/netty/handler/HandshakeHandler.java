package com.example.netty.handler;

import com.example.netty.protocol.*;
import com.example.netty.session.Session;
import com.example.netty.session.SessionManager;
import com.example.netty.session.WhiteListManager;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.InetSocketAddress;

/**
 * 发起握手的处理器Handler
 * 握手的发起是在客户端和服务端TCP链路建立成功通道被激活时
 * 握手消息的接入和安全认证在服务端处理
 * 两个节点通信时，发起通信的一方是客户端，接收通信的一方是服务端
 */
public class HandshakeHandler extends ChannelInboundHandlerAdapter {
    
    private static final Logger logger = LogManager.getLogger(HandshakeHandler.class);
    private int mode;
    
    public HandshakeHandler(int mode) {
        this.mode = mode;
    }

    //当连接刚被建立时，需要发送握手请求
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        String remoteAddress = ctx.channel().remoteAddress() != null ? 
            ctx.channel().remoteAddress().toString() : "unknown";
        
        if (mode == NettyMode.CLIENT.value()) {
            logger.info("客户端连接建立，准备发送握手请求 - 远程地址: {}", remoteAddress);
            String channelId = ctx.channel().id().asLongText();
            long sessionId = SessionManager.getInstance().getSessionId(channelId);
            Packet handshakeRequestPacket = createHandshakeRequestPacket(sessionId);
            ctx.writeAndFlush(handshakeRequestPacket);
            logger.info("握手请求已发送 - 远程地址: {}, 会话ID: {}", remoteAddress, sessionId);
        } else if(mode == NettyMode.SERVER.value()) {
            logger.info("服务端检测到新连接，启动握手超时检查 - 远程地址: {}", remoteAddress);
            //检查是否在指定时间范围内把握手请求发送过来
            new HandshakeRequestTimeoutThread(ctx).start();
        }
        ctx.fireChannelActive();
    }

    //创建握手请求数据包
    private Packet createHandshakeRequestPacket(long sessionId) throws IOException, ProtocolException {
        Packet packet = Packet.builder()
            .sessionId(sessionId)
            .type(PacketType.HandshakeRequest.value())
            .level(PacketLevel.DEFAULT.value())
            .body(new HandshakeRequest())
            .build();
        return packet;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        Packet packet = (Packet) msg;
        String remoteAddress = ctx.channel().remoteAddress() != null ? 
            ctx.channel().remoteAddress().toString() : "unknown";
        
        logger.info("HandshakeHandler收到数据包 - 远程地址: {}, 包类型: {}", 
                   remoteAddress, packet.getHeader().getType());
        
        //对不同请求的处理
        if (isHandshakeRequest(packet)) {
            logger.info("处理握手请求 - 远程地址: {}", remoteAddress);
            handleHandshakeRequest(ctx, packet);
        } else if (isHandshakeResponse(packet)) {
            logger.info("处理握手响应 - 远程地址: {}", remoteAddress);
            handleHandshakeResponse(ctx, packet);
        } else {
            logger.debug("非握手相关数据包，传递给下一个处理器 - 远程地址: {}", remoteAddress);
            ctx.fireChannelRead(msg);
        }
    }

    //是否是握手请求
    private boolean isHandshakeRequest(Packet packet) {
        return packet.getHeader().getType() == PacketType.HandshakeRequest.value();
    }

    //是否是握手响应
    private boolean isHandshakeResponse(Packet packet) {
        return packet.getHeader().getType() == PacketType.HandshakeResponse.value();
    }

    //处理握手请求
    private void handleHandshakeRequest(ChannelHandlerContext ctx, Packet packet) throws IOException, ProtocolException {
        String remoteAddress = ctx.channel().remoteAddress() != null ? 
            ctx.channel().remoteAddress().toString() : "unknown";
        
        Packet handshakeResponsePacket = null;
        //如果当前连接已经存在一个session了，说明握手已经进行过了，此时是重复握手
        if (existSession(ctx)) {
            logger.warn("重复握手请求 - 远程地址: {}", remoteAddress);
            handshakeResponsePacket = createHandshakeResponsePacket(ctx, packet, false, HandshakeResponse.SESSION_EXISTED_ERROR_MESSAGE);
        }
        //如果发送握手请求的机器IP，不在白名单列表里，则为非法请求
        else if(!inWhiteList(ctx)) {
            logger.warn("IP不在白名单中 - 远程地址: {}", remoteAddress);
            handshakeResponsePacket = createHandshakeResponsePacket(ctx, packet, false, HandshakeResponse.NOT_IN_WHITE_LIST_ERROR_MESSAGE);
        }
        //当前连接不存在重复session，同时握手请求ip地址在白名单里
        else {
            logger.info("握手请求验证通过，创建会话 - 远程地址: {}", remoteAddress);
            initSession(ctx);
            handshakeResponsePacket = createHandshakeResponsePacket(ctx, packet, true, null);
        }
        ctx.writeAndFlush(handshakeResponsePacket);
        logger.info("握手响应已发送 - 远程地址: {}", remoteAddress);
    }

    //判断当前连接是否已经存在一个session了
    private boolean existSession(ChannelHandlerContext ctx) {
        String remoteAddress = ctx.channel().remoteAddress().toString();
        SessionManager sessionManager = SessionManager.getInstance();
        Session session = sessionManager.getSession(remoteAddress);
        return session != null;
    }

    //判断发送握手请求过来的机器IP地址，是否在白名单里
    private boolean inWhiteList(ChannelHandlerContext ctx) {
        InetSocketAddress socketAddress = (InetSocketAddress) ctx.channel().remoteAddress();
        String ip = socketAddress.getAddress().getHostAddress();
        WhiteListManager whiteListManager = WhiteListManager.getInstance();
        boolean inWhiteList = whiteListManager.inWhiteList(ip);
        return inWhiteList;
    }

    private void initSession(ChannelHandlerContext ctx) {
        String remoteAddress = ctx.channel().remoteAddress().toString();
        SessionManager sessionManager = SessionManager.getInstance();
        sessionManager.putSession(remoteAddress, new Session(remoteAddress));
    }

    //创建握手应答Packet对象
    private Packet createHandshakeResponsePacket(ChannelHandlerContext ctx, Packet handshakeRequestPacket, boolean success, String errorMessage) throws IOException, ProtocolException {
        HandshakeRequest handshakeRequest = (HandshakeRequest) handshakeRequestPacket.getBody();
        HandshakeResponse handshakeResponse = success ? HandshakeResponse.success(handshakeRequest.getRequestId()) :
        HandshakeResponse.error(handshakeRequest.getRequestId(), errorMessage);
        Packet packet = Packet.builder()
            .sessionId(handshakeRequestPacket.getHeader().getSessionId())
            .type(PacketType.HandshakeResponse.value())
            .level(PacketLevel.DEFAULT.value())
            .body(handshakeResponse)
            .build();
        return packet;
    }

    //处理握手响应
    private void handleHandshakeResponse(ChannelHandlerContext ctx, Packet packet) {
        HandshakeResponse handshakeResponse = (HandshakeResponse) packet.getBody();
        //如果是握手成功了
        if (handshakeResponse.isSuccess()) {
            logger.info("handshake success.");
        }
        //如果是握手失败了
        else {
            logger.error(handshakeResponse.getErrorMessage());
            ctx.close();
        }
    }

    //握手请求超时没收到检查的线程
    private class HandshakeRequestTimeoutThread extends Thread {
        private static final long HANDSHAKE_REQUEST_TIMEOUT_THRESHOLD = 1 * 60 * 1000;
        private ChannelHandlerContext ctx;
        
        public HandshakeRequestTimeoutThread(ChannelHandlerContext ctx) {
            this.ctx = ctx;
        }

        @Override
        public void run() {
            try {
                //休眠1分钟，1分钟后再继续(1分钟后线程才能被唤醒, await则可以随时被唤醒)
                Thread.sleep(HANDSHAKE_REQUEST_TIMEOUT_THRESHOLD);
            } catch (InterruptedException e) {
                logger.error("HandshakeRequestTimeoutThread interrupted exception.");
            }
            if (!existSession(ctx)) {
                logger.error("Client did not send handshake request in 1 minute.");
                ctx.close();
            }
        }
    }
}
