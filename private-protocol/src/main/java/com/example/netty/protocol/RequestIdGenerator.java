package com.example.netty.protocol;

import java.util.UUID;

/**
 * 请求ID生成组件
 */
public class RequestIdGenerator {
    
    public static String generate() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
