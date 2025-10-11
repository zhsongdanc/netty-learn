package com.example.netty.server;

import com.example.netty.handler.ConnectionLogHandler;
import com.example.netty.handler.HandshakeHandler;
import com.example.netty.handler.KeepAliveHandler;
import com.example.netty.handler.SessionIdHandler;
import com.example.netty.protocol.NettyMode;
import com.example.netty.protocol.PacketDecoder;
import com.example.netty.protocol.PacketEncoder;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 私有协议栈的服务端
 */
public class NettyServer {
    
    private static final Logger logger = LogManager.getLogger(NettyServer.class);
    private static final int MAX_FRAME_LENGTH = 1024 * 1024;
    private static final int LENGTH_FIELD_OFFSET = 4;
    private static final int LENGTH_FIELD_LENGTH = 4;

    public void bind(int port) throws Exception {
        EventLoopGroup bossEventLoopGroup = new NioEventLoopGroup();
        EventLoopGroup workerEventLoopGroup = new NioEventLoopGroup();

        try {
            ServerBootstrap serverBootstrap = new ServerBootstrap();
            serverBootstrap.group(bossEventLoopGroup, workerEventLoopGroup)
            .channel(NioServerSocketChannel.class)
            .option(ChannelOption.SO_BACKLOG, 100)
            .childHandler(new ChannelInitializer<SocketChannel>() {
                @Override
                protected void initChannel(SocketChannel ch) throws Exception {
                    ch.pipeline()
                    .addLast(new ConnectionLogHandler())  // 连接日志处理器，放在最前面
                    .addLast(new PacketEncoder())
                    .addLast(new PacketDecoder(MAX_FRAME_LENGTH, LENGTH_FIELD_OFFSET, LENGTH_FIELD_LENGTH))
                    .addLast(new SessionIdHandler(false))
                    .addLast(new HandshakeHandler(NettyMode.SERVER.value()))
                    .addLast(new KeepAliveHandler());
                }
            });
            
            ChannelFuture channelFuture = serverBootstrap.bind(port).sync();
            logger.info("Netty server started on port: {}", port);
            channelFuture.channel().closeFuture().sync();
        } finally {
            bossEventLoopGroup.shutdownGracefully();
            workerEventLoopGroup.shutdownGracefully();
        }
    }
}
