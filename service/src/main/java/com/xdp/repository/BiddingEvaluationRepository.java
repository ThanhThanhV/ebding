package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ActionHistory;
import com.xdp.model.BiddingEvaluation;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BiddingEvaluationRepository extends BaseRepo<BiddingEvaluation, Long> {
    BiddingEvaluation findByCompanyIdAndIdAndStatus(Long companyId, Long id, Integer status);

    List<BiddingEvaluation> findByCompanyIdAndStatus(Long companyId, Integer status);
    @Query(value = "SELECT be " +
            "from BiddingEvaluation be " +
            "join BiddingDocument bd on be.biddingPackageCode = bd.biddingCode " +
            "where be.companyId = :companyId " +
            "and (bd.createBy in (:userIds) or COALESCE(:full, 0) = 1" +
            " OR (:follow = 1 AND :biddingPackageCode IS NOT NULL AND be.biddingPackageCode IN (:biddingPackageCode)))" +
            " and be.status = :status ")
    List<BiddingEvaluation> findByCompanyIdAndBiddingPackageCodeStatus(Long companyId, Integer full, List<String> userIds,int follow, List<String> biddingPackageCode, Integer status);
    Optional<BiddingEvaluation> findByCompanyIdAndCodeAndStatus(Long companyId, String code, Integer status);

    List<BiddingEvaluation> findByCompanyIdAndBiddingPackageCodeAndStatus(Long companyId, String packageCode, Integer status);
    Optional<BiddingEvaluation> findByCompanyIdAndBiddingPackageCodeAndVendorCodeAndStatus(Long companyId, String packageCode,
                                                                                       String vendorCode, Integer status);

    Optional<BiddingEvaluation> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, int entityActive, long processInstanceId);
}
