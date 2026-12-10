package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PoGrIntegrationConfigHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public interface PoGrIntegrationConfigHistoryRepository extends BaseRepo<PoGrIntegrationConfigHistory, String> {
    Page<PoGrIntegrationConfigHistory> findAllByCompanyIdOrderByActionTimeDesc(Long companyId, Pageable pageable);
}
