package com.xdp.service;

import com.xdp.annotation.SwitchCompany;
import com.xdp.cache.service.RedisCacheManager;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;

@Service
@Slf4j
public class TestPortalService extends BasePortalService  {

    public TestPortalService(RedisCacheManager _redisCacheManager) {
        super(_redisCacheManager);
    }

    @SwitchCompany
    public boolean testSwitchCid(Long cid, Pageable pageable) throws Exception {
        Long masterCompanyId = this.getCacheCompanyByCompanyId(cid);
        return false;
    }
}
