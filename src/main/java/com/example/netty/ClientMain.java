package com.example.netty;

import com.example.netty.client.NettyClient;

/**
 * 客户端启动类
 */
public class ClientMain {
    
    public static void main(String[] args) {
        NettyClient client = new NettyClient();
        try {
            client.connect("127.0.0.1", 8008);
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            client.shutdown();
        }
    }
}
