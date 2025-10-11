package com.example.netty.protocol;

/**
 * 数据包类型枚举
 */
public enum PacketType {
    HandshakeRequest(1),
    HandshakeResponse(2),
    KeepAlivePing(3),
    KeepAlivePong(4);
    
    private byte value;

    PacketType(int value) {
        this.value = (byte) value;
    }

    public byte value() {
        return value;
    }
}
