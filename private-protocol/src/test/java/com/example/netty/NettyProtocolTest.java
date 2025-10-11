package com.example.netty;

import com.example.netty.client.NettyClient;
import com.example.netty.server.NettyServer;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Netty私有协议栈测试
 */
public class NettyProtocolTest {

    @Test
    public void testNettyProtocol() throws Exception {
        // 启动服务端
        ExecutorService serverExecutor = Executors.newSingleThreadExecutor();
        serverExecutor.submit(() -> {
            try {
                NettyServer server = new NettyServer();
                server.bind(8008);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // 等待服务端启动
        Thread.sleep(2000);

        // 启动客户端
        ExecutorService clientExecutor = Executors.newSingleThreadExecutor();
        clientExecutor.submit(() -> {
            try {
                NettyClient client = new NettyClient();
                client.connect("127.0.0.1", 8008);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        // 运行测试30秒
        Thread.sleep(30000);

        // 关闭线程池
        serverExecutor.shutdown();
        clientExecutor.shutdown();
        
        // 等待线程池关闭
        serverExecutor.awaitTermination(5, TimeUnit.SECONDS);
        clientExecutor.awaitTermination(5, TimeUnit.SECONDS);
    }
}
