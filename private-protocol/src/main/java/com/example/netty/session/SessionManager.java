package com.example.netty.session;

import io.netty.channel.ChannelHandlerContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 连接会话管理
 */
public class SessionManager {
    
    private SessionManager() {
    }
    
    private static class Singleton {
        static SessionManager instance = new SessionManager();
    }
    
    public static SessionManager getInstance() {
        return Singleton.instance;
    }

    //用来记录channelId和sessionId的map
    private Map<String, Long> sessionIds = new ConcurrentHashMap<String, Long>();
    //用来记录address和session的map，可判断请求是否重复
    private Map<String, Session> sessions = new ConcurrentHashMap<String, Session>();
    
    public void putSessionId(String channelId, Long sessionId) {
        sessionIds.put(channelId, sessionId);
    }
    
    public Long getSessionId(String channelId) {
        return sessionIds.get(channelId);
    }
    
    public Long getSessionId(ChannelHandlerContext ctx) {
        String channelId = ctx.channel().id().asLongText();
        return sessionIds.get(channelId);
    }
    
    public void putSession(String remoteAddress, Session session) {
        sessions.put(remoteAddress, session);
    }
    
    public Session getSession(String remoteAddress) {
        return sessions.get(remoteAddress);
    }
    
    public void removeSession(String remoteAddress) {
        sessions.remove(remoteAddress);
    }
}
