package com.example.netty.protocol;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 数据包
 * encode编码：把这种自定义协议对象转换为字节数组
 * decode解码：拿到一段完整的字节数组之后，解决粘包拆包问题，然后把完整字节数组还原自定义协议对象
 */
public class Packet {
    private static final int ZERO_BYTES = 0;
    private static final int SESSION_ID_BYTES = 8;
    private static final int TYPE_BYTES = 1;
    private static final int LEVEL_BYTES = 1;
    private static final int EXTEND_HEADERS_SIZE_BYTES = 4;
    private static final int BODY_SIZE_BYTES = 4;
    private static final int BODY_CLAZZ_SIZE_BYTES = 4;

    private Header header = new Header();
    private Object body = new Body();
    private byte[] bodyBytes;
    private String bodyClazz;

    //4个字节检验值：magic number + major version + minor version
    private int crc = 0xabef0101;
    //完整header+body大小，解决粘包拆包问题，4个字节大小
    private int packetSize = ZERO_BYTES;

    public class Header {
        //节点之间建立的会话的id，物理链路一旦建立好了以后，就必然会分配一个唯一的sessionId，8个字节大小
        private long sessionId;
        //数据包类型，区分包是个什么，握手请求包，握手应答包
        private byte type;
        //数据包重要级别
        private byte level;
        //扩展消息头
        private Map<String, Object> extendHeaders = new HashMap<String, Object>();
        //扩展消息头序列化后的字节数组
        private byte[] extendHeadersBytes;
        
        public long getSessionId() { return sessionId; }
        public void setSessionId(long sessionId) { this.sessionId = sessionId; }
        public byte getType() { return type; }
        public void setType(byte type) { this.type = type; }
        public byte getLevel() { return level; }
        public void setLevel(byte level) { this.level = level; }
        public Map<String, Object> getExtendHeaders() { return extendHeaders; }
        public void setExtendHeaders(Map<String, Object> extendHeaders) { this.extendHeaders = extendHeaders; }
        public byte[] getExtendHeadersBytes() { return extendHeadersBytes; }
        public void setExtendHeadersBytes(byte[] extendHeadersBytes) { this.extendHeadersBytes = extendHeadersBytes; }
    }

    public class Body {
        private byte[] bytes;
    }

    public int getCrc() { return crc; }
    public void setCrc(int crc) { this.crc = crc; }
    public int getPacketSize() { return packetSize; }
    public void setPacketSize(int packetSize) { this.packetSize = packetSize; }
    public Header getHeader() { return header; }
    public void setHeader(Header header) { this.header = header; }
    public Object getBody() { return body; }
    public void setBody(Object body) { this.body = body; }
    public byte[] getBodyBytes() { return bodyBytes; }
    public void setBodyBytes(byte[] bodyBytes) { this.bodyBytes = bodyBytes; }
    public String getBodyClazz() { return bodyClazz; }
    public void setBodyClazz(String bodyClazz) { this.bodyClazz = bodyClazz; }
    
    public static class Builder {
        private Packet packet = new Packet();
        
        public Builder crc(int crc) { packet.setCrc(crc); return this; }
        public Builder packetSize(int packetSize) { packet.setPacketSize(packetSize); return this; }
        public Builder sessionId(long sessionId) { packet.getHeader().setSessionId(sessionId); return this; }
        public Builder type(byte type) { packet.getHeader().setType(type); return this; }
        public Builder level(byte level) { packet.getHeader().setLevel(level); return this; }
        public Builder extendHeader(String key, Object val) { packet.getHeader().getExtendHeaders().put(key, val); return this; }
        public Builder extendHeaders(Map<String, Object> extendHeaders) { packet.getHeader().setExtendHeaders(extendHeaders); return this; }
        public Builder body(Object body) { packet.setBody(body); return this; }
        
        public Packet build() throws IOException, ProtocolException {
            if (packet.getBody() == null) {
                throw new ProtocolException("packet body is null.");
            }
            if (packet.getPacketSize() > 0) {
                return packet;
            }
            byte[] extendHeadersBytes = SerializeUtils.serialize(packet.getHeader().getExtendHeaders());
            packet.getHeader().setExtendHeadersBytes(extendHeadersBytes);
            byte[] bodyBytes = SerializeUtils.serialize(packet.getBody());
            packet.setBodyBytes(bodyBytes);
            packet.setBodyClazz(packet.getBody().getClass().getName());
            int packageSize = ZERO_BYTES + SESSION_ID_BYTES + TYPE_BYTES + LEVEL_BYTES
                + EXTEND_HEADERS_SIZE_BYTES + packet.getHeader().getExtendHeadersBytes().length
                + BODY_SIZE_BYTES + packet.getBodyBytes().length
                + BODY_CLAZZ_SIZE_BYTES + packet.getBodyClazz().getBytes().length;
            packet.setPacketSize(packageSize);
            return packet;
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
