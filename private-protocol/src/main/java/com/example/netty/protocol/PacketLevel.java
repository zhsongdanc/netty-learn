package com.example.netty.protocol;

/**
 * 数据包重要级别枚举
 */
public enum PacketLevel {
    DEFAULT(1);
    
    private byte value;

    PacketLevel(int value) {
        this.value = (byte) value;
    }

    public byte value() {
        return value;
    }
}
