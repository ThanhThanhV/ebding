package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.StateHistory;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;


@Repository
public interface StateHistoryRepository extends BaseRepo<StateHistory, String> {
    Optional<StateHistory> findByCompanyIdAndRefTypeAndRefIdAndState(Long companyId, String refType, String refId, String state);
    List<StateHistory> findByCompanyIdAndRefTypeAndRefIdOrderByCreateDateDesc(Long companyId, String refType, String refId);

    @Query(value = "SELECT s FROM StateHistory s WHERE s.companyId = :companyId " +
            "AND s.refId = :refId " +
            "AND s.state = :state " +
            "AND s.status = 1")
    Page<StateHistory> filter(@Param("companyId") Long companyId,
                              @Param("refId") String refId,
                              @Param("state") String state,
                              Pageable pageable);


    Page<StateHistory> findByCompanyIdAndStateAndRefId(Long companyId,String state, String refId,Pageable pageable);
}
