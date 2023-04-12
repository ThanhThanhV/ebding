package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EmailConfig;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmailConfigRepository extends BaseRepo<EmailConfig, String> {

    Optional<EmailConfig> findByRefIdAndRefType(String refId, String refType);
}
