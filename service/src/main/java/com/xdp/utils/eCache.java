package com.xdp.utils;

import com.google.common.collect.Sets;
import com.xdp.cache.service.RedisCache;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class eCache {
    public static <ID> Map<ID, Map<String, Object>> getFromCache(RedisCache<ID, Map<String, Object>> redisCache, Set<ID> ids) {
        Map<ID, Map<String, Object>> results = new ConcurrentHashMap<>();
        Set<ID> cacheKey = redisCache.getMapCache().keySet();
        Set<ID> cached = Sets.intersection(ids, cacheKey);
        if (cached != null && !cached.isEmpty()) {
            results = redisCache.getMapCache().getAll(cached);
        }
        return results;
    }
}
