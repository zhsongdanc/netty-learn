package com.example.netty.handler;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 连接日志处理器
 * 用于记录连接的建立和断开
 */
public class ConnectionLogHandler extends ChannelInboundHandlerAdapter {
    
    private static final Logger logger = LogManager.getLogger(ConnectionLogHandler.class);
    
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        String remoteAddress = ctx.channel().remoteAddress() != null ? 
            ctx.channel().remoteAddress().toString() : "unknown";
        String localAddress = ctx.channel().localAddress() != null ? 
            ctx.channel().localAddress().toString() : "unknown";
        
        logger.info("=== 新连接建立 ===");
        logger.info("远程地址: {}", remoteAddress);
        logger.info("本地地址: {}", localAddress);
        logger.info("Channel ID: {}", ctx.channel().id().asLongText());
        logger.info("==================");
        
        super.channelActive(ctx);
    }
    
    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        String remoteAddress = ctx.channel().remoteAddress() != null ? 
            ctx.channel().remoteAddress().toString() : "unknown";
        
        logger.info("=== 连接断开 ===");
        logger.info("远程地址: {}", remoteAddress);
        logger.info("Channel ID: {}", ctx.channel().id().asLongText());
        logger.info("================");
        
        super.channelInactive(ctx);
    }
    
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        String remoteAddress = ctx.channel().remoteAddress() != null ? 
            ctx.channel().remoteAddress().toString() : "unknown";
        
        logger.error("=== 连接异常 ===");
        logger.error("远程地址: {}", remoteAddress);
        logger.error("异常信息: {}", cause.getMessage(), cause);
        logger.error("================");
        
        super.exceptionCaught(ctx, cause);
    }
}
