package com.example.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class CacheService {
    
    private Map<String, Object> dashboardCache = new HashMap<>();
    private long cacheTimestamp = 0;
    private static final long CACHE_DURATION = 5000;
    
    public Map<String, Object> getDashboardCache() {
        return new HashMap<>(dashboardCache);
    }
    
    public long getCacheTimestamp() {
        return cacheTimestamp;
    }
    
    public void setDashboardCache(Map<String, Object> cache, long timestamp) {
        this.dashboardCache = new HashMap<>(cache);
        this.cacheTimestamp = timestamp;
    }
    
    public void clearCache() {
        dashboardCache.clear();
        cacheTimestamp = 0;
    }
    
    public boolean isCacheValid() {
        return System.currentTimeMillis() - cacheTimestamp < CACHE_DURATION && !dashboardCache.isEmpty();
    }
}