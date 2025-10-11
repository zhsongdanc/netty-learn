package com.example.netty;

import com.example.netty.server.NettyServer;

/**
 * 服务端启动类
 */
public class ServerMain {
    
    public static void main(String[] args) {
        NettyServer server = new NettyServer();
        try {
            server.bind(8080);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
