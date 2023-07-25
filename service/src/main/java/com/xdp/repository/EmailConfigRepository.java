package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EmailConfig;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailConfigRepository extends BaseRepo<EmailConfig, String> {

    List<EmailConfig> findByCompanyIdAndApplicationAndTempCodeAndTempAction(
            Long companyId, String application, String tempCode, String tempAction);

    void deleteByCompanyIdAndApplicationAndTempCodeAndTempAction(
            Long companyId, String app, String tempCode, String tempAction);


}
