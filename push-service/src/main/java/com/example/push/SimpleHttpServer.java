package com.example.push;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.*;
import io.netty.util.CharsetUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

/**
 * 简单的HTTP服务器，用于提供HTML页面
 */
public class SimpleHttpServer {
    private static final Logger logger = LogManager.getLogger(SimpleHttpServer.class);
    private static final int HTTP_PORT = 8080;

    public void start() throws Exception {
        EventLoopGroup bossGroup = new NioEventLoopGroup();
        EventLoopGroup workerGroup = new NioEventLoopGroup();

        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline()
                                    .addLast(new HttpServerCodec())
                                    .addLast(new HttpObjectAggregator(65536))
                                    .addLast(new SimpleHttpServerHandler());
                        }
                    });

            ChannelFuture future = bootstrap.bind(HTTP_PORT).sync();
            logger.info("HTTP Server started on port " + HTTP_PORT);
            logger.info("Open http://localhost:" + HTTP_PORT + " in your browser");
            future.channel().closeFuture().sync();
        } finally {
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }

    private static class SimpleHttpServerHandler extends SimpleChannelInboundHandler<FullHttpRequest> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) throws Exception {
            String uri = request.uri();
            if ("/".equals(uri)) {
                uri = "/index.html";
            }

            // 从classpath加载HTML文件
            String content = loadHtmlContent(uri);
            if (content == null) {
                send404(ctx);
                return;
            }

            ByteBuf contentBuf = Unpooled.copiedBuffer(content, CharsetUtil.UTF_8);
            FullHttpResponse response = new DefaultFullHttpResponse(
                    HttpVersion.HTTP_1_1,
                    HttpResponseStatus.OK,
                    contentBuf
            );

            response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/html; charset=UTF-8");
            response.headers().set(HttpHeaderNames.CONTENT_LENGTH, contentBuf.readableBytes());

            ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
        }

        private String loadHtmlContent(String uri) {
            try {
                URL resource = getClass().getClassLoader().getResource("webapp" + uri);
                if (resource == null) {
                    return null;
                }
                try (InputStream is = resource.openStream()) {
                    byte[] bytes = new byte[is.available()];
                    is.read(bytes);
                    return new String(bytes, CharsetUtil.UTF_8);
                }
            } catch (IOException e) {
                logger.error("Failed to load HTML content: " + uri, e);
                return null;
            }
        }

        private void send404(ChannelHandlerContext ctx) {
            String content = "<html><body><h1>404 Not Found</h1></body></html>";
            ByteBuf contentBuf = Unpooled.copiedBuffer(content, CharsetUtil.UTF_8);
            FullHttpResponse response = new DefaultFullHttpResponse(
                    HttpVersion.HTTP_1_1,
                    HttpResponseStatus.NOT_FOUND,
                    contentBuf
            );
            response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/html; charset=UTF-8");
            response.headers().set(HttpHeaderNames.CONTENT_LENGTH, contentBuf.readableBytes());
            ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            logger.error("HTTP Server Handler exception", cause);
            ctx.close();
        }
    }

    public static void main(String[] args) throws Exception {
        new SimpleHttpServer().start();
    }
}
