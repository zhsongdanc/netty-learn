package com.example.netty.protocol;

/**
 * Netty模式枚举
 */
public enum NettyMode {
    CLIENT(1),
    SERVER(2);
    
    private int value;
    
    NettyMode(int value) {
        this.value = value;
    }
    
    public int value() {
        return value;
    }
}
