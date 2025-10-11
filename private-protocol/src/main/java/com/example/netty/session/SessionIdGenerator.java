package com.example.netty.session;

import java.util.UUID;

/**
 * 会话id生成组件
 */
public class SessionIdGenerator {
    
    public static long generate() {
        String uuid = UUID.randomUUID().toString();
        return uuid.hashCode();
    }
}
