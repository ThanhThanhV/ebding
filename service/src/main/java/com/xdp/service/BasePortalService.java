package com.xdp.service;

import com.xdp.cache.service.RedisCache;
import com.xdp.cache.service.RedisCacheManager;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public abstract class BasePortalService {
    public final static String SYSTEM_CACHE_PREFIX = "system_config";
    private final Long masterCompanyId;
    private RedisCacheManager redisCacheManager;
    public BasePortalService(RedisCacheManager _redisCacheManager) {
        this.masterCompanyId = null;
        this.redisCacheManager = _redisCacheManager;
    }

    public <ID> Map<ID, Map<String, Object>> getFromCache(RedisCache<ID, Map<String, Object>> redisCache, Long cid) {
        Map<ID, Map<String, Object>> results = new ConcurrentHashMap<>();
        Set<ID> cacheKey = redisCache.getMapCache().keySet();
//        Set<ID> cached = Sets.intersection(ids, cacheKey);
//        if (cached != null && !cached.isEmpty()) {
//            results = redisCache.getMapCache().getAll(cached);
//        }
        return results;
    }

    public Long switchCompany(Long cid) {
        RedisCache<String, Map<String, Object>> systemConfigCache = redisCacheManager.getCache(SYSTEM_CACHE_PREFIX);
        Map<String, Map<String, Object>> results = getFromCache(systemConfigCache, cid);
//        Set<String> diff = Sets.difference(users, results.keySet());
//        if (!diff.isEmpty()) {
//            results = fetchData(userCache, fetchUserInfo(cid, props, diff), results);
//        }
//        return results;
//        return cid;
        //@@@FIXME: gia lập để xử lý sau
        return Long.valueOf(2969598393569280L);
    }

    public <ID> Map<ID, Map<String, Object>> fetchData(RedisCache<ID, Map<String, Object>> redisCache, Map<ID, Map<String, Object>> dataFetch, Map<ID, Map<String, Object>> results) {
        dataFetch.forEach((key, value) -> {
            redisCache.put(key, value);
            results.put(key, value);
        });
        return results;
    }

}

