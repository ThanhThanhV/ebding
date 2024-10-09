package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationForm;
import com.xdp.model.History;
import com.xdp.model.StateHistory;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface HistoryRepository extends BaseRepo<History, String> {
    Page<History> findByRefTypeAndRefId(String refType, String refId, Pageable pageable);

@Query(value = "select  h " +
        "from History h" +
        " where h.companyId = :companyId" +
        " and h.refType in ('EvaluationForm','EvaluationType','EvaluationCriteria')" +
        " and (h.refId = :refId or h.parentRef = :parentRef) " +
        " and h.status =1 " +
        "order by h.modifiedDate desc ")
    Page<History> findByCompanyIdAndParentRefAndRefId(Long companyId, String parentRef,String refId, Pageable pageable);


    @Query(value = "select h from History h " +
            "where h.companyId = :companyId " +
            "and (:parentRef is null or h.parentRef = :parentRef) " +
            "and (:refId is null or h.refId = :refId) " +
            "and (:refType is null or h.refType = :refType) " +
            "order by h.modifiedDate desc")
    Page<History> findByCompanyIdAndParentRefAndRefIdAndRefType(
            @Param("companyId") Long companyId,
            @Param("parentRef") String parentRef,
            @Param("refId") String refId,
            @Param("refType") String refType,
            Pageable pageable
    );
}

