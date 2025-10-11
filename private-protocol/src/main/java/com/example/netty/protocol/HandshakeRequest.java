package com.example.netty.protocol;

import java.io.Serializable;

/**
 * 握手请求
 */
public class HandshakeRequest implements Serializable {
    private String requestId = RequestIdGenerator.generate();
    
    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
}
