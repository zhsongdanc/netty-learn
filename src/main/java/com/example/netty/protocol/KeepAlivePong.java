package com.example.netty.protocol;

import java.io.Serializable;

/**
 * 探测Pong包
 */
public class KeepAlivePong implements Serializable {
    private String requestId;
    
    public KeepAlivePong() {
    }
    
    public KeepAlivePong(String requestId) {
        this.requestId = requestId;
    }
    
    public String getRequestId() {
        return requestId;
    }
    
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
}
