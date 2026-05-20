package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.CompetitiveEvaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface CompetitiveEvaluationRepository extends BaseRepo<CompetitiveEvaluation, Long> {

    Optional<CompetitiveEvaluation> findByIdAndCompanyId(Long id, Long companyId);

    Optional<CompetitiveEvaluation> findByCompanyIdAndStatusAndProcessInstanceId(Long companyId, Integer status, Long processInstanceId);

    boolean existsByCodeAndCompanyId(String code, Long companyId);

    @Query("SELECT e FROM CompetitiveEvaluation e WHERE e.companyId = :cid " +
           "AND (CAST(:query AS string) IS NULL OR LOWER(e.code) LIKE %:query% OR LOWER(e.name) LIKE %:query%) " +
           "AND (CAST(:biddingPackageCode AS string) IS NULL OR e.biddingPackageCode = :biddingPackageCode) " +
           "AND (e.createDate >= :fromDate OR coalesce(:fromDate, e.createDate) = e.createDate) " +
           "AND (e.createDate <= :toDate OR coalesce(:toDate, e.createDate) = e.createDate)")
    Page<CompetitiveEvaluation> filter(@Param("cid") Long cid,
                                       @Param("query") String query,
                                       @Param("biddingPackageCode") String biddingPackageCode,
                                       @Param("fromDate") Instant fromDate,
                                       @Param("toDate") Instant toDate,
                                       Pageable pageable);
}
