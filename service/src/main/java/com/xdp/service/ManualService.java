package com.xdp.service;

import com.xdp.cache.service.RedisCacheManager;
import com.xdp.cache.service.XdpCacheManager;
import com.xdp.extern.UserExternService;

import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

@Service
@Log4j2
public class ManualService  {
    private final UserExternService userExternService;

    public ManualService(UserExternService userExternService) {
        this.userExternService = userExternService;
    }

    public HashMap putGrantGroupUsers(Long cid, String uid, Long groupId, List<HashMap> cmd) {
        return userExternService.putGrantGroupUsers(cid, groupId, cmd);
    }

}
