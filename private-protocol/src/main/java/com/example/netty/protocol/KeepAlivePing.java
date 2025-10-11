package com.example.netty.protocol;

import java.io.Serializable;

/**
 * 探测Ping包
 */
public class KeepAlivePing implements Serializable {
    private String requestId = RequestIdGenerator.generate();
    
    public String getRequestId() {
        return requestId;
    }
    
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
}
