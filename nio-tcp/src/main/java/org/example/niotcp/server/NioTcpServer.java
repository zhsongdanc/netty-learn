package org.example.niotcp.server;

import org.example.niotcp.protocol.ProtocolCodec;
import org.example.niotcp.protocol.TcpMessage;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;

/**
 * 一个教学型 NIO TCP 服务端。
 *
 * 你可以配合 Wireshark 观察：
 * 1. TCP 三次握手
 * 2. 客户端连续发送多条业务消息时的粘包现象
 * 3. 服务端如何通过 length 字段恢复消息边界
 * 4. 服务端回写 ACK 时 OP_WRITE 的工作方式
 */
public class NioTcpServer {

    private static final int PORT = 18080;
    private static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) throws IOException {
        Selector selector = Selector.open();
        ServerSocketChannel serverChannel = ServerSocketChannel.open();
        serverChannel.configureBlocking(false);
        serverChannel.bind(new InetSocketAddress(PORT));
        serverChannel.register(selector, SelectionKey.OP_ACCEPT);

        System.out.println("NIO TCP server started, listen port=" + PORT);

        while (true) {
            selector.select();
            Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();
            while (iterator.hasNext()) {
                SelectionKey key = iterator.next();
                iterator.remove();

                if (!key.isValid()) {
                    continue;
                }

                try {
                    if (key.isAcceptable()) {
                        accept(selector, key);
                    }
                    if (key.isReadable()) {
                        read(key);
                    }
                    if (key.isWritable()) {
                        write(key);
                    }
                } catch (IOException e) {
                    closeKey(key, "io exception: " + e.getMessage());
                } catch (RuntimeException e) {
                    closeKey(key, "protocol exception: " + e.getMessage());
                }
            }
        }
    }

    private static void accept(Selector selector, SelectionKey key) throws IOException {
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
        SocketChannel clientChannel = serverChannel.accept();
        if (clientChannel == null) {
            return;
        }

        clientChannel.configureBlocking(false);
        ClientSession session = new ClientSession();
        clientChannel.register(selector, SelectionKey.OP_READ, session);

        System.out.println("accepted client: " + clientChannel.getRemoteAddress());
    }

    private static void read(SelectionKey key) throws IOException {
        SocketChannel channel = (SocketChannel) key.channel();
        ClientSession session = (ClientSession) key.attachment();

        int readBytes = channel.read(session.readBuffer);
        if (readBytes == -1) {
            closeKey(key, "client closed");
            return;
        }

        if (readBytes == 0) {
            return;
        }

        List<TcpMessage> messages = ProtocolCodec.decode(session.readBuffer);
        for (TcpMessage message : messages) {
            System.out.println("server recv type=" + message.getType() + ", payload=" + message.getPayload());

            String ackText = "ack at " + LocalDateTime.now() + " for [" + message.getPayload() + "]";
            session.writeQueue.offer(ProtocolCodec.encode(new TcpMessage(TcpMessage.TYPE_ACK, ackText)));
        }

        if (!session.writeQueue.isEmpty()) {
            // 有待发送数据时再关注 OP_WRITE，避免空轮询。
            key.interestOps(key.interestOps() | SelectionKey.OP_WRITE);
        }
    }

    private static void write(SelectionKey key) throws IOException {
        SocketChannel channel = (SocketChannel) key.channel();
        ClientSession session = (ClientSession) key.attachment();

        while (!session.writeQueue.isEmpty()) {
            ByteBuffer buffer = session.writeQueue.peek();
            channel.write(buffer);

            if (buffer.hasRemaining()) {
                // Socket 发送缓冲区满了，下次收到可写事件再继续发。
                return;
            }

            session.writeQueue.poll();
        }

        // 数据发完后移除 OP_WRITE，回到“只读”状态。
        key.interestOps(key.interestOps() & ~SelectionKey.OP_WRITE);
    }

    private static void closeKey(SelectionKey key, String reason) {
        try {
            System.out.println("close connection, reason=" + reason);
            key.channel().close();
        } catch (IOException ignored) {
        }
        key.cancel();
    }

    private static final class ClientSession {
        private final ByteBuffer readBuffer = ByteBuffer.allocate(BUFFER_SIZE);
        private final Queue<ByteBuffer> writeQueue = new ArrayDeque<ByteBuffer>();
    }
}
