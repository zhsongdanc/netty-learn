package com.example.netty.protocol;

/**
 * 协议异常类
 */
public class ProtocolException extends Exception {
    
    public ProtocolException(String message) {
        super(message);
    }
    
    public ProtocolException(String message, Throwable cause) {
        super(message, cause);
    }
}
