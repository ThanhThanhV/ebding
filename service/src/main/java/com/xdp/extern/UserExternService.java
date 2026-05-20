package com.xdp.extern;

import com.esotericsoftware.minlog.Log;
import com.google.common.collect.Sets;
import com.xdp.cache.service.LocalCache;
import com.xdp.cache.service.RedisCache;
import com.xdp.cache.service.RedisCacheManager;
import com.xdp.cache.service.XdpCache;
import com.xdp.command.RoleCloneOrGetCommand;
import com.xdp.dto.UserInfoDto;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.utils.HttpUtils;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.user.share.UserConstant;
import com.xdp.utils.eCache;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.xdp.user.share.UserService;

import jakarta.annotation.PostConstruct;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserExternService  {
    public final static String USER_CACHE_PREFIX = "user";

    @Value("${nspace.cache.expires}")
    public Long duration;
    @Value("${nspace.cache.expireAfter}")
    public String expireAfter;
    @Value("${nspace.service.user.URL:nothing}")
    public String UserURL;
    @Value("${nspace.service.user.key:nothing}")
    public String UserKey;
    @Value("${nspace.service.user.headers}")
    public String UserHeaders;
    @Autowired
    UserService userService;

    private final HttpRequestService httpRequestService;
    private final EmployeeExternService employeeExternService;

    private RedisCacheManager redisCacheManager;

    private LocalCache<String, String> cacheUser;
    private LocalCache<String, HashMap<String, Object>> cacheUserDataPermission;
    private LocalCache<String, HashMap<String, Object>> cacheEmployee;
    private String supperUserId = null;

    @PostConstruct
    public void init() {
        cacheUser = new LocalCache(30L, expireAfter);
        cacheUserDataPermission = new LocalCache(5L, expireAfter);
        cacheEmployee = new LocalCache(1L, expireAfter);
        JsonObject headers = new JsonObject(this.UserHeaders);
        supperUserId = headers.getString("uid");
    }
    public UserInfoDto getUserInfoByUserName(String userId, long companyId, String userName) {
        Map<String, Object> mapUser = userService.getUserByUserName(companyId, userName);
        return MapperUtils.map(mapUser, UserInfoDto.class);
    }

    public Map<String, Map<String, Object>> getUserInfoByUserIdS(
            long companyId,
            List<String> userIds
    ) throws Exception {

        Map<String, Map<String, Object>> results = new HashMap<>();

        if (userIds == null || userIds.isEmpty()) {
            return results;
        }

        Set<String> ids = new HashSet<>(userIds);

        XdpCache<String, Object> entityCache =
                redisCacheManager.getCache(USER_CACHE_PREFIX);

        for (String id : ids) {
            Object cached = entityCache.get(id);

            if (cached instanceof Map<?, ?> cachedMap) {
                results.put(id, (Map<String, Object>) cachedMap);
            }
        }

        Set<String> diff = new HashSet<>(Sets.difference(ids, results.keySet()));

        if (!diff.isEmpty()) {
            Map<String, Map<String, Object>> response =
                    userService.getUserInfo(companyId, diff);

            if (response != null) {
                for (Map.Entry<String, Map<String, Object>> entry : response.entrySet()) {
                    Map<String, Object> userInfo = entry.getValue();

                    if (userInfo == null || userInfo.get(UserConstant.ID_KEY) == null) {
                        continue;
                    }

                    String id = String.valueOf(userInfo.get(UserConstant.ID_KEY));

                    entityCache.put(id, userInfo);
                    results.put(id, userInfo);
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
        String email = cacheUser.get(id);
        if (email == null) {
            try {
                Map<String, Map<String, Object>> response = userService.getUserInfo(companyId, List.of(id));
                if (response != null) {
                    if (response.containsKey(id)) {
                        email = (String) response.get(id).get("username");
                        cacheUser.put(id, email);
                    }
                }
            } catch (Exception ex) {
                Log.error(ex.getMessage());
            }
        }
        return email;
    }

    public List<String> getUserGroups(Long companyId, String uid) {
        return userService.getUserGroups(companyId, uid);
    }


    public HashMap putGrantGroupUsers(long companyId, long groupId, List<HashMap> requestData) {
        String uri = UserURL + "/group/grant-group-users/" + groupId;
        Object data = httpRequestService.putRequest(UserKey, companyId, supperUserId, uri, requestData);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        return MapperUtils.map(data, HashMap.class);
    }

    public UserInfoDto getUserInfoByUserName(long companyId, String userName) {
        Map<String, Object> mapUser = userService.getUserByUserName(companyId, userName);
        return MapperUtils.map(mapUser, UserInfoDto.class);
    }

    public List<UserInfoDto> getUserInfoByUserNames(long companyId, List<String> userNames) {
        HashMap<String, Object> requestData = new HashMap<>() {{
           put("users", userNames);
        }};
        String uri = UserURL + "/user/byUsernames";
        Object data = httpRequestService.postRequest(UserKey, companyId, supperUserId, uri, requestData);

        return MapperUtils.map(((ArrayList<?>) data), UserInfoDto.class);
    }

    public HashMap<String, Object> getEmployeeByEmail(Long companyId, String email) {
        return employeeExternService.findByEmail(companyId, email);
    }

    public HashMap<String, Object> getEmployeeById(Long companyId, String id) {
        //set cache
        HashMap<String, Object> response = cacheEmployee.get(id);
        if (response == null) {
            String email = getLocalCacheUserById(companyId, id);
            try {
                response = employeeExternService.findByEmail(companyId, email);
                if (response != null) {
                    cacheEmployee.put(id, response);
                }
            } catch (Exception ex) {
                Log.error(ex.getMessage());
            }
        }
        return response;
    }

    public HashMap cloneRole(long companyId, Long srcRoleId, RoleCloneOrGetCommand requestData) {
        String uri = UserURL + "/role/clone-role-menu/" + srcRoleId + "?policyData=true";
        Object data = httpRequestService.putRequest(UserKey, companyId, supperUserId, uri, requestData);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        return MapperUtils.map(data, HashMap.class);
    }

    public HashMap addUserToRole(long companyId, Long roleId, List<String> userIds) {
        List<HashMap> requestData = new ArrayList<>();
        userIds.forEach(userId -> {
            requestData.add(
                    new HashMap<>(){{
                        put("userId", userId);
                        put("groupId", 0);
                        put("status", 1);
                    }}
            );
        });
        String uri = UserURL + "/role/grant-role-users/" + roleId;
        Object data = httpRequestService.putRequest(UserKey, companyId, supperUserId, uri, requestData);
        if (data instanceof List<?>) {
            return MapperUtils.map(((ArrayList<?>) data).get(0), HashMap.class);
        }
        return MapperUtils.map(data, HashMap.class);
    }

    public Map<String, Object> getUserDataPermission(Long cid, String uid, String application) {

//        Map<String, Object> userDataPermission = userService.getUserDataPermission(cid, uid, application, null, null);
        Map<String, Object> userDataPermission = null;
        if (userDataPermission == null) {
            userDataPermission = userService.getUserDataPermission(cid, uid);
            if (userDataPermission != null) {
                cacheUserDataPermission.put(uid, (HashMap<String, Object>) userDataPermission);
            }
        }

        return userDataPermission;
    }
}
