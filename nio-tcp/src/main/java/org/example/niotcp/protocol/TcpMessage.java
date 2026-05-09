package org.example.niotcp.protocol;

import java.nio.charset.StandardCharsets;

/**
 * 一个很适合抓包观察的简单应用层消息。
 *
 * 协议格式：
 * 1. magic   2字节，固定值 0xCAFE，用于快速识别报文开始
 * 2. version 1字节，协议版本
 * 3. type    1字节，消息类型
 * 4. length  4字节，payload 的字节长度
 * 5. payload N字节，UTF-8 文本内容
 */
public class TcpMessage {

    public static final short MAGIC = (short) 0xCAFE;
    public static final byte VERSION = 1;

    public static final byte TYPE_HELLO = 1;
    public static final byte TYPE_DATA = 2;
    public static final byte TYPE_ACK = 3;

    private final byte type;
    private final String payload;

    public TcpMessage(byte type, String payload) {
        this.type = type;
        this.payload = payload;
    }

    public byte getType() {
        return type;
    }

    public String getPayload() {
        return payload;
    }

    public byte[] payloadBytes() {
        return payload.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String toString() {
        return "TcpMessage{" +
                "type=" + type +
                ", payload='" + payload + '\'' +
                '}';
    }
}
