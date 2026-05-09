package org.example.niotcp.protocol;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 编解码器重点演示：
 * 1. 如何自己定义“消息边界”
 * 2. 如何处理 TCP 半包/粘包
 * 3. 为什么要正确使用 flip / compact
 */
public final class ProtocolCodec {

    private static final int HEADER_SIZE = 2 + 1 + 1 + 4;

    private ProtocolCodec() {
    }

    public static ByteBuffer encode(TcpMessage message) {
        byte[] payload = message.payloadBytes();
        ByteBuffer buffer = ByteBuffer.allocate(HEADER_SIZE + payload.length);
        buffer.putShort(TcpMessage.MAGIC);
        buffer.put(TcpMessage.VERSION);
        buffer.put(message.getType());
        buffer.putInt(payload.length);
        buffer.put(payload);
        buffer.flip();
        return buffer;
    }

    public static List<TcpMessage> decode(ByteBuffer readBuffer) {
        List<TcpMessage> messages = new ArrayList<TcpMessage>();

        // 切换到读模式，从 position=0 读到 limit=当前已写入的位置。
        readBuffer.flip();

        while (true) {
            if (readBuffer.remaining() < HEADER_SIZE) {
                break;
            }

            readBuffer.mark();

            short magic = readBuffer.getShort();
            byte version = readBuffer.get();
            byte type = readBuffer.get();
            int length = readBuffer.getInt();

            if (magic != TcpMessage.MAGIC) {
                throw new IllegalStateException("invalid magic: " + Integer.toHexString(magic & 0xFFFF));
            }
            if (version != TcpMessage.VERSION) {
                throw new IllegalStateException("unsupported version: " + version);
            }
            if (length < 0) {
                throw new IllegalStateException("invalid payload length: " + length);
            }

            if (readBuffer.remaining() < length) {
                // 包体还没收全，回退到报文头起点，等待下次继续读。
                readBuffer.reset();
                break;
            }

            byte[] payload = new byte[length];
            readBuffer.get(payload);
            messages.add(new TcpMessage(type, new String(payload, StandardCharsets.UTF_8)));
        }

        // 未读完的数据前移，为下一次 SocketChannel.read 继续追加腾出空间。
        readBuffer.compact();
        return messages;
    }
}
