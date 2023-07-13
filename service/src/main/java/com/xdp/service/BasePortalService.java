package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.xdp.cache.service.LocalCache;
import com.xdp.cache.service.RedisCache;
import com.xdp.cache.service.RedisCacheManager;
import com.xdp.dto.SystemConfigContentDto;
import com.xdp.dto.SystemConfigDto;
import com.xdp.kafka.service.EventPublish;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.repository.SystemConfigRepository;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public abstract class BasePortalService {
    public final static String SYSTEM_CACHE_PREFIX = "system_config";
    private final Long masterCompanyId;
    private RedisCacheManager redisCacheManager;
    private Map<Long, Long> cacheGroup;

    @PostConstruct
    public void init() {
        cacheGroup = new HashMap<>();
    }

    public BasePortalService(RedisCacheManager _redisCacheManager) {
        this.masterCompanyId = null;
        this.redisCacheManager = _redisCacheManager;
    }

    private Object getConfig(Long cid) {
        SystemConfigDto config = StaticContextAccessor.getBean(SystemConfigService.class).getData(cid, "system");
        return config.getContent();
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
//        RedisCache<String, Map<String, Object>> systemConfigCache = redisCacheManager.getCache(SYSTEM_CACHE_PREFIX);
//        Map<String, Map<String, Object>> results = getFromCache(systemConfigCache, cid);
//        Set<String> diff = Sets.difference(users, results.keySet());
//        if (!diff.isEmpty()) {
//            results = fetchData(userCache, fetchUserInfo(cid, props, diff), results);
//        }
//        return results;
//        return cid;
        //@@@FIXME: gia lập để xử lý sau
        // nếu chưa có cached:
        SystemConfigContentDto config = MapperUtils.map(getConfig(cid), SystemConfigContentDto.class);
        if (Objects.equals(config.getSource(), cid)) {
            return config.getDestination();
        } else {
            return config.getSource();
        }
    }

    public Long getCacheCompanyByCompanyId(Long companyId) {
        //set cache
        if (!cacheGroup.containsKey(companyId)) {
            try {
                Long response = switchCompany(companyId);
                if (response != null) {
                    cacheGroup.put(companyId, response);
                }
            } catch (Exception ex) {
                Log.error(ex.getMessage());
            }
        }
        return cacheGroup.get(companyId);
    }

    public <ID> Map<ID, Map<String, Object>> fetchData(RedisCache<ID, Map<String, Object>> redisCache, Map<ID, Map<String, Object>> dataFetch, Map<ID, Map<String, Object>> results) {
        dataFetch.forEach((key, value) -> {
            redisCache.put(key, value);
            results.put(key, value);
        });
        return results;
    }

}

