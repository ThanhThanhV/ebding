package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.StateHistory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface StateHistoryRepository extends BaseRepo<StateHistory, String> {
    Optional<StateHistory> findByCompanyIdAndRefTypeAndRefIdAndState(Long companyId, String refType, String refId, String state);
    List<StateHistory> findByCompanyIdAndRefTypeAndRefIdOrderByCreateDateDesc(Long companyId, String refType, String refId);
}
