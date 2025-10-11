package com.example.netty.session;

/**
 * 连接会话
 */
public class Session {
    private String remoteAddress;
    
    public Session(String remoteAddress) {
        this.remoteAddress = remoteAddress;
    }
    
    public String getRemoteAddress() {
        return remoteAddress;
    }
    
    public void setRemoteAddress(String remoteAddress) {
        this.remoteAddress = remoteAddress;
    }
}
