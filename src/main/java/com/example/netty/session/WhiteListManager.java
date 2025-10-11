package com.example.netty.session;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 白名单管理器
 */
public class WhiteListManager {
    
    private WhiteListManager() {
        whiteList.add("127.0.0.1");
        whiteList.add("localhost");
    }
    
    private static class Singleton {
        static WhiteListManager instance = new WhiteListManager();
    }
    
    public static WhiteListManager getInstance() {
        return Singleton.instance;
    }
    
    private List<String> whiteList = new CopyOnWriteArrayList<String>();
    
    public boolean inWhiteList(String ip) {
        return whiteList.contains(ip);
    }
    
    public void addToWhiteList(String ip) {
        whiteList.add(ip);
    }
    
    public void removeFromWhiteList(String ip) {
        whiteList.remove(ip);
    }
}
