package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.History;
import com.xdp.model.StateHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;


@Repository
public interface HistoryRepository extends BaseRepo<History, String> {
    Page<History> findByRefTypeAndRefId(String refType, String refId, Pageable pageable);

    Page<History> findByCompanyIdAndParentRefOrderByModifiedDateDesc(Long companyId, String parentRef, Pageable pageable);
}