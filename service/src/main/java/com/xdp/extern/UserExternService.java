package com.xdp.extern;

import com.esotericsoftware.minlog.Log;
import com.google.common.collect.Sets;
import com.xdp.cache.service.LocalCache;
import com.xdp.cache.service.RedisCache;
import com.xdp.cache.service.RedisCacheManager;
import com.xdp.dto.UserInfoDto;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.user.share.UserConstant;
import com.xdp.utils.eCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.xdp.user.share.UserService;

import javax.annotation.PostConstruct;
import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Log4j2
@RequiredArgsConstructor
public class UserExternService implements Loggable {
    public final static String USER_CACHE_PREFIX = "user";

    @Value("${nspace.cache.expires}")
    public Long duration;
    @Value("${nspace.cache.expireAfter}")
    public String expireAfter;

    @Autowired
    UserService userService;

    private RedisCacheManager redisCacheManager;

    private LocalCache<String, String> cacheGroup;

    @PostConstruct
    public void init() {
        cacheGroup = new LocalCache(30L, expireAfter);
    }
    public UserInfoDto getUserInfoByUserName(String userId, long companyId, String userName) {
        Map<String, Object> mapUser = userService.getUserByUserName(companyId, userName);
        return MapperUtils.map(mapUser, UserInfoDto.class);
    }

    public Map<String, Map<String, Object>> getUserInfoByUserIdS(long companyId, List<String> userIds) throws Exception {
        Set<String> ids = new HashSet<>(userIds);
        RedisCache<String, Map<String, Object>> entityCache = redisCacheManager.getCache(USER_CACHE_PREFIX);
        Map<String, Map<String, Object>> results = eCache.getFromCache(entityCache, ids);
        Set<String> diff = Sets.difference(ids, results.keySet());
        if (!diff.isEmpty()) {
            Map<String, Map<String, Object>> response = userService.getUserInfo(companyId, ids);
            if (response != null) {
                for(Map.Entry<String, Map<String, Object>> entry : response.entrySet()) {
                    String id = String.valueOf(entry.getValue().get(UserConstant.ID_KEY).toString());
                    entityCache.put(id, entry.getValue());
                    results.put(id, entry.getValue());
                }
            }
        }
        return results;
    }
    public UserInfoDto getUserInfoByUserId(long companyId, String userId) throws Exception {
        Map<String, Map<String, Object>> results = getUserInfoByUserIdS(companyId, List.of(userId));
        if (results.size() == 0) return null;
        if (results.containsKey(userId)) return MapperUtils.map(results.get(userId), UserInfoDto.class);
        return null;
    }

    public String getLocalCacheUserById(Long companyId, String id) {
        //set cache
        String email = cacheGroup.get(id);
        if (email == null) {
            try {
                Map<String, Map<String, Object>> response = userService.getUserInfo(companyId, List.of(id));
                if (response != null) {
                    if (response.containsKey(id)) {
                        email = (String) response.get(id).get("username");
                        cacheGroup.put(id, email);
                    }
                }
            } catch (Exception ex) {
                Log.error(ex.getMessage());
            }
        }
        return email;
    }
}
