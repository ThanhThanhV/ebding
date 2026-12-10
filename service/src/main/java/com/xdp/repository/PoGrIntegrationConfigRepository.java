package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PoGrIntegrationConfig;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PoGrIntegrationConfigRepository extends BaseRepo<PoGrIntegrationConfig, String> {
    Optional<PoGrIntegrationConfig> findFirstByCompanyId(Long companyId);
}
