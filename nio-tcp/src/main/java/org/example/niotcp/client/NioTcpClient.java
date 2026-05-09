package org.example.niotcp.client;

import org.example.niotcp.protocol.ProtocolCodec;
import org.example.niotcp.protocol.TcpMessage;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;

/**
 * 一个配套的 NIO 客户端。
 *
 * 为了方便抓包，这个客户端会：
 * 1. 建立连接后先发一条 hello
 * 2. 然后连续发送几条 data 消息
 * 3. 每条消息文本都比较直观，便于在 Wireshark 里过滤观察
 */
public class NioTcpClient {

    private static final String HOST = "127.0.0.1";
    private static final int PORT = 18080;
    private static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) throws IOException {
        Selector selector = Selector.open();
        SocketChannel channel = SocketChannel.open();
        channel.configureBlocking(false);
        channel.connect(new InetSocketAddress(HOST, PORT));

        ClientState state = new ClientState();
        channel.register(selector, SelectionKey.OP_CONNECT, state);

        while (true) {
            selector.select(1000);

            Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();
            while (iterator.hasNext()) {
                SelectionKey key = iterator.next();
                iterator.remove();

                if (!key.isValid()) {
                    continue;
                }

                if (key.isConnectable()) {
                    finishConnect(key);
                }
                if (key.isReadable()) {
                    read(key);
                }
                if (key.isWritable()) {
                    write(key);
                }
            }
        }
    }

    private static void finishConnect(SelectionKey key) throws IOException {
        SocketChannel channel = (SocketChannel) key.channel();
        ClientState state = (ClientState) key.attachment();

        if (!channel.finishConnect()) {
            return;
        }

        System.out.println("client connected to server");

        state.writeQueue.offer(ProtocolCodec.encode(new TcpMessage(
                TcpMessage.TYPE_HELLO,
                "hello server, now=" + LocalDateTime.now()
        )));

        for (int i = 1; i <= 3; i++) {
            state.writeQueue.offer(ProtocolCodec.encode(new TcpMessage(
                    TcpMessage.TYPE_DATA,
                    "data packet #" + i + ", capture me in wireshark"
            )));
        }

        key.interestOps(SelectionKey.OP_READ | SelectionKey.OP_WRITE);
    }

    private static void read(SelectionKey key) throws IOException {
        SocketChannel channel = (SocketChannel) key.channel();
        ClientState state = (ClientState) key.attachment();

        int readBytes = channel.read(state.readBuffer);
        if (readBytes == -1) {
            channel.close();
            key.cancel();
            return;
        }

        if (readBytes == 0) {
            return;
        }

        List<TcpMessage> messages = ProtocolCodec.decode(state.readBuffer);
        for (TcpMessage message : messages) {
            System.out.println("client recv type=" + message.getType() + ", payload=" + message.getPayload());
        }
    }

    private static void write(SelectionKey key) throws IOException {
        SocketChannel channel = (SocketChannel) key.channel();
        ClientState state = (ClientState) key.attachment();

        while (!state.writeQueue.isEmpty()) {
            ByteBuffer buffer = state.writeQueue.peek();
            channel.write(buffer);

            if (buffer.hasRemaining()) {
                return;
            }

            state.writeQueue.poll();
        }

        key.interestOps(SelectionKey.OP_READ);
    }

    private static final class ClientState {
        private final ByteBuffer readBuffer = ByteBuffer.allocate(BUFFER_SIZE);
        private final Queue<ByteBuffer> writeQueue = new ArrayDeque<ByteBuffer>();
    }
}
