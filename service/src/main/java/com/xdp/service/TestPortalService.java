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
public class TestPortalService extends BasePortalService<Document, String, DocumentRepository> implements Loggable {

    public TestPortalService(DocumentRepository repository, RedisCacheManager _redisCacheManager) {
        super(repository, _redisCacheManager);
    }

    @SwitchCompany
    public boolean testSwitchCid(Long cid, Pageable pageable) throws Exception {
        Long masterCompanyId = this.switchCompany(cid);
        return false;
    }
}
