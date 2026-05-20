package com.xdp.service;

import com.xdp.cache.service.RedisCacheManager;
import com.xdp.cache.service.XdpCacheManager;
import com.xdp.extern.UserExternService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

@Service
@Slf4j
public class ManualService  {
    private final UserExternService userExternService;

    public ManualService(UserExternService userExternService) {
        this.userExternService = userExternService;
    }

    public HashMap putGrantGroupUsers(Long cid, String uid, Long groupId, List<HashMap> cmd) {
        return userExternService.putGrantGroupUsers(cid, groupId, cmd);
    }

}
