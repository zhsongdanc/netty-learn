package com.example.netty.protocol;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Map;

/**
 * 数据包解码器
 */
public class PacketDecoder extends LengthFieldBasedFrameDecoder {
    
    private static final Logger logger = LogManager.getLogger(PacketDecoder.class);
    
    /**
     * 解码器会负责粘包和拆包的处理，确保拿到的ByteBuf是一段完整的协议对象字节数据
     * frame是一个数据帧，就是一个完整的协议对象字节数据
     * maxFrameLength，设定一下这个协议对象的帧数据的最大的大小
     * lengthFieldOffset，代表帧数据有多少自己的field，它的offset是哪一位
     * 从offset那个位置开始读，读lengthFieldLength个字节数量，就可以了
     */
    public PacketDecoder(int maxFrameLength, int lengthFieldOffset, int lengthFieldLength) {
        super(maxFrameLength, lengthFieldOffset, lengthFieldLength);
    }

    @Override
    protected Object decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        // 记录连接信息
        String remoteAddress = ctx.channel().remoteAddress() != null ? 
            ctx.channel().remoteAddress().toString() : "unknown";
        logger.info("PacketDecoder.decode() 被调用 - 来源: {}, 可读字节数: {}", 
                   remoteAddress, in.readableBytes());
        
        ByteBuf frame = (ByteBuf) super.decode(ctx, in);
        if (frame == null) {
            logger.debug("数据不够完整，等待更多数据 - 来源: {}", remoteAddress);
            return null;
        }
        
        logger.info("成功解码一个完整数据包 - 来源: {}, 数据包大小: {}", 
                   remoteAddress, frame.readableBytes());
        
        Packet packet = Packet.builder()
            .crc(frame.readInt())
            .packetSize(frame.readInt())
            .sessionId(frame.readLong())
            .type(frame.readByte())
            .level(frame.readByte())
            .extendHeaders(decodeExtendHeaders(frame))
            .body(decodeBody(frame))
            .build();
        
        logger.info("数据包解析完成 - 来源: {}, 包类型: {}, 会话ID: {}", 
                   remoteAddress, packet.getHeader().getType(), packet.getHeader().getSessionId());
        
        return packet;
    }

    private Map<String, Object> decodeExtendHeaders(ByteBuf in) throws IOException {
        int extendHeadersBytesSize = in.readInt();
        byte[] extendHeadersBytes = new byte[extendHeadersBytesSize];
        in.readBytes(extendHeadersBytes);
        @SuppressWarnings("unchecked")
        Map<String, Object> extendHeaders = (Map<String, Object>)SerializeUtils.deserialize(extendHeadersBytes, Map.class);
        return extendHeaders;
    }

    private Object decodeBody(ByteBuf in) throws IOException, ClassNotFoundException {
        int bodyBytesSize = in.readInt();
        byte[] bodyBytes = new byte[bodyBytesSize];
        in.readBytes(bodyBytes);

        int bodyClazzBytesSize = in.readInt();
        byte[] bodyClazzBytes = new byte[bodyClazzBytesSize];
        in.readBytes(bodyClazzBytes);

        String bodyClazzString = new String(bodyClazzBytes);
        Class<?> bodyClazz = Class.forName(bodyClazzString);
        Object body = SerializeUtils.deserialize(bodyBytes, bodyClazz);

        return body;
    }
}
