package com.xdp.service;

import com.xdp.annotation.SwitchCompany;
import com.xdp.cache.service.RedisCacheManager;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.Document;
import com.xdp.repository.DocumentRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;

@Service
@Log4j2
public class TestPortalService extends BasePortalService implements Loggable {

    public TestPortalService(RedisCacheManager _redisCacheManager) {
        super(_redisCacheManager);
    }

    @SwitchCompany
    public boolean testSwitchCid(Long cid, Pageable pageable) throws Exception {
        Long masterCompanyId = this.switchCompany(cid);
        return false;
    }
}
