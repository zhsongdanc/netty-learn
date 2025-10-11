package com.example.netty.client;

import com.example.netty.handler.HandshakeHandler;
import com.example.netty.handler.KeepAliveHandler;
import com.example.netty.handler.SessionIdHandler;
import com.example.netty.protocol.NettyMode;
import com.example.netty.protocol.PacketDecoder;
import com.example.netty.protocol.PacketEncoder;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 可断网重连的客户端
 */
public class NettyClient {
    
    private static final Logger logger = LogManager.getLogger(NettyClient.class);
    private static final int SCHEDULED_THREAD_NUM = 1;
    private static final int MAX_FRAME_LENGTH = 1024 * 1024;
    private static final int LENGTH_FIELD_OFFSET = 4;
    private static final int LENGTH_FIELD_LENGTH = 4;

    private ScheduledExecutorService threadPool = Executors.newScheduledThreadPool(SCHEDULED_THREAD_NUM);
    private EventLoopGroup eventLoopGroup = new NioEventLoopGroup();

    public void connect(final String host, final int port) throws InterruptedException {
        try {
            Bootstrap bootstrap = new Bootstrap();
            bootstrap.group(eventLoopGroup)
            .channel(NioSocketChannel.class)
            .option(ChannelOption.TCP_NODELAY, true)
            .handler(new ChannelInitializer<SocketChannel>() {
                @Override
                protected void initChannel(SocketChannel ch) throws Exception {
                    ch.pipeline()
                    .addLast(new PacketEncoder())
                    .addLast(new PacketDecoder(MAX_FRAME_LENGTH, LENGTH_FIELD_OFFSET, LENGTH_FIELD_LENGTH))
                    .addLast(new SessionIdHandler(true))
                    .addLast(new HandshakeHandler(NettyMode.CLIENT.value()))
                    .addLast(new KeepAliveHandler());
                }
            });
            ChannelFuture channelFuture = bootstrap.connect(new InetSocketAddress(host, port)).sync();
            channelFuture.channel().closeFuture().sync();//阻塞等待直到连接被关闭
        } finally {
            //如果连接被关闭了，上面的closeFuture().sync()就不会再进行阻塞，于是下面的代码就会被执行进行重连
            threadPool.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        TimeUnit.SECONDS.sleep(5);
                        try {
                            //递归调用
                            connect(host, port);
                        } catch(InterruptedException e) {
                            logger.error("Netty client connect error.");
                        }
                    } catch (InterruptedException e) {
                        logger.error("Socket channel close thread interrupted exception.");
                    }
                }
            });
        }
    }
    
    public void shutdown() {
        threadPool.shutdown();
        eventLoopGroup.shutdownGracefully();
    }
}
