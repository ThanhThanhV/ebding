package com.xdp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.google.common.collect.Sets;
import com.xdp.bsr.exception.BsrException;
import com.xdp.bsrlib.utils.enums.DocumentTypeEnum;
import com.xdp.cache.service.RedisCache;
import com.xdp.cache.service.RedisCacheManager;
import com.xdp.command.*;
import com.xdp.dto.DocumentDto;
import com.xdp.dto.PolicyAndDeployNoticeDto;
import com.xdp.event.PolicyAnDeployEvent;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StringGeneratorUtils;
import com.xdp.model.Document;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.model.VendorSelectionPlan;
import com.xdp.repository.DocumentRepository;
import com.xdp.repository.PolicyAndDeployRepository;
import com.xdp.repository.VendorSelectionPlanRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.DocumentStatusEnum;
import com.xdp.utils.enums.EOStateEnum;
import com.xdp.utils.enums.VspStateEnum;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;


public abstract class BasePortalService<E extends PersistableEntity, ID extends Serializable, R extends BaseRepo<E, ID>> extends BaseService {
    public final static String SYSTEM_CACHE_PREFIX = "system_config";
    private final Long masterCompanyId;
    private RedisCacheManager redisCacheManager;
    public BasePortalService(R repository, RedisCacheManager _redisCacheManager) {
        super(repository);
        this.masterCompanyId = null;
        this.redisCacheManager = _redisCacheManager;
    }

    public BasePortalService(R repository, Class<E> entityClass, RedisCacheManager _redisCacheManager) {
        super(repository, entityClass);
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

    public Long switchCompany(Long cid) throws Exception {
        RedisCache<String, Map<String, Object>> systemConfigCache = redisCacheManager.getCache(SYSTEM_CACHE_PREFIX);
        Map<String, Map<String, Object>> results = getFromCache(systemConfigCache, cid);
//        Set<String> diff = Sets.difference(users, results.keySet());
//        if (!diff.isEmpty()) {
//            results = fetchData(userCache, fetchUserInfo(cid, props, diff), results);
//        }
//        return results;
        return cid;
    }

    public <ID> Map<ID, Map<String, Object>> fetchData(RedisCache<ID, Map<String, Object>> redisCache, Map<ID, Map<String, Object>> dataFetch, Map<ID, Map<String, Object>> results) {
        dataFetch.forEach((key, value) -> {
            redisCache.put(key, value);
            results.put(key, value);
        });
        return results;
    }

}

