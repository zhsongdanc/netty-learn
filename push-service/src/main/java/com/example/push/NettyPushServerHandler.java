package com.example.push;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import io.netty.handler.codec.http.websocketx.*;
import io.netty.util.CharsetUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Netty推送服务器处理器
 */
public class NettyPushServerHandler extends SimpleChannelInboundHandler<Object> {
    private static final Logger logger = LogManager.getLogger(NettyPushServerHandler.class);
    private static final int RESPONSE_CODE_OK = 200;
    
    private WebSocketServerHandshaker webSocketServerHandshaker;

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        logger.info("Client Connection Established: " + ctx.channel());
        ChannelManager.add(ctx.channel());
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        logger.info("Client Disconnected: " + ctx.channel());
        ChannelManager.remove(ctx.channel());
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof FullHttpRequest) {
            handleHttpRequest(ctx, (FullHttpRequest) msg);
        } else if(msg instanceof WebSocketFrame) {
            handleWebSocketFrame(ctx, (WebSocketFrame) msg);
        }
    }

    @Override
    public void channelReadComplete(ChannelHandlerContext ctx) throws Exception {
        ctx.flush();
    }

    /**
     * 处理WebSocket帧
     */
    private void handleWebSocketFrame(ChannelHandlerContext ctx, WebSocketFrame webSocketFrame) {
        // WebSocket网页客户端发送的是ping消息，它会不停的ping服务端，看看长连接是否存活和有效
        if (webSocketFrame instanceof PingWebSocketFrame) {
            logger.info("Receive ping frame from client: " + ctx.channel());
            WebSocketFrame pongWebSocketFrame = new PongWebSocketFrame(webSocketFrame.content().retain());
            ctx.channel().write(pongWebSocketFrame);
            return;
        }

        // WebSocket网页客户端发送一个请求过来，请求关闭这个WebSocket连接
        if (webSocketFrame instanceof CloseWebSocketFrame) {
            logger.info("Receive close WebSocket request from client: " + ctx.channel());
            webSocketServerHandshaker.close(ctx.channel(), ((CloseWebSocketFrame) webSocketFrame).retain());
            return;
        }

        // WebSocket网页客户端发送请求，但它不是text文本请求
        if (!(webSocketFrame instanceof TextWebSocketFrame)) {
            logger.error("Netty Push Server only support text frame, does not support other type frame.");
            String errorMsg = String.format("%s type frame is not supported.", webSocketFrame.getClass().getName());
            throw new UnsupportedOperationException(errorMsg);
        }

        // WebSocket网页客户端发送一个文本请求过来，是TextFrame类型的
        String request = ((TextWebSocketFrame)webSocketFrame).text();
        logger.info("Receive text frame[" + request + "] from client: " + ctx.channel());

        // 构建响应
        TextWebSocketFrame response = new TextWebSocketFrame(request);
        // 发送给所有连接，全连接推送
        ChannelManager.pushToAllChannels(response);
    }

    /**
     * 处理HTTP请求（WebSocket握手）
     */
    private void handleHttpRequest(ChannelHandlerContext ctx, FullHttpRequest request) {
        if (!request.decoderResult().isSuccess() || (!"websocket".equals(request.headers().get("Upgrade")))) {
            DefaultFullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.BAD_REQUEST);
            sendHttpResponse(ctx, request, response);
            return;
        }
        logger.info("Receive handshake request from client: " + ctx.channel());

        // 握手建立
        WebSocketServerHandshakerFactory factory = new WebSocketServerHandshakerFactory("ws://localhost:8998/push", null, false);
        webSocketServerHandshaker = factory.newHandshaker(request);
        if (webSocketServerHandshaker == null) {
            WebSocketServerHandshakerFactory.sendUnsupportedVersionResponse(ctx.channel());
        } else {
            webSocketServerHandshaker.handshake(ctx.channel(), request);
            logger.info("Netty push server handshake with client: " + ctx.channel());
        }
    }

    /**
     * 发送HTTP响应
     */
    private void sendHttpResponse(ChannelHandlerContext ctx, FullHttpRequest request, DefaultFullHttpResponse response) {
        if (response.status().code() != RESPONSE_CODE_OK) {
            ByteBuf byteBuf = Unpooled.copiedBuffer(response.status().toString(), CharsetUtil.UTF_8);
            response.content().writeBytes(byteBuf);
            logger.info("Http Response is not ok: " + byteBuf.toString(CharsetUtil.UTF_8));
            byteBuf.release();
        }
        ChannelFuture channelFuture = ctx.channel().writeAndFlush(response);
        if (response.status().code() != RESPONSE_CODE_OK) {
            channelFuture.addListener(ChannelFutureListener.CLOSE);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        logger.error("Netty Push Server Handler exception caught.", cause);
        ctx.close();
    }
}
