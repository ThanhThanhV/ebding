package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ObjectAssign;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface ObjectAssignRepository extends BaseRepo<ObjectAssign, String> {
    Optional<ObjectAssign> findByCompanyIdAndRefTypeAndRefIdAndUserId(Long companyId, String refType, String refId, String userId);
    Page<ObjectAssign> findByCompanyId(Long companyId, Pageable pageable);
}
