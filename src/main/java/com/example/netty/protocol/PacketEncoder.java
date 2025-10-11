package com.example.netty.protocol;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;

import java.util.List;

/**
 * 数据包编码器
 */
public class PacketEncoder extends MessageToMessageEncoder<Packet> {
    
    @Override
    protected void encode(ChannelHandlerContext ctx, Packet msg, List<Object> out) throws Exception {
        Packet packet = msg;
        if (packet == null || packet.getHeader() == null) {
            throw new ProtocolException("packet or header is null.");
        }
        //分配一块不在内存池子里的临时内存块，底层就是一个byte[]字节数组
        ByteBuf byteBuf = Unpooled.buffer();
        byteBuf.writeInt(packet.getCrc());
        byteBuf.writeInt(packet.getPacketSize());
        byteBuf.writeLong(packet.getHeader().getSessionId());
        byteBuf.writeByte(packet.getHeader().getType());
        byteBuf.writeByte(packet.getHeader().getLevel());
        byteBuf.writeInt(packet.getHeader().getExtendHeadersBytes().length);
        byteBuf.writeBytes(packet.getHeader().getExtendHeadersBytes());
        byteBuf.writeInt(packet.getBodyBytes().length);
        byteBuf.writeBytes(packet.getBodyBytes());
        byteBuf.writeInt(packet.getBodyClazz().getBytes().length);
        byteBuf.writeBytes(packet.getBodyClazz().getBytes());
        out.add(byteBuf);
    }
}
