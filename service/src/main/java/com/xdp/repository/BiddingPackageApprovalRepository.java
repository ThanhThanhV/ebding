package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageApproval;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface BiddingPackageApprovalRepository extends BaseRepo<BiddingPackageApproval, Long> {
    Optional<BiddingPackageApproval> findByCompanyIdAndIdAndStatus(Long companyId, Long id, int status);

    Optional<BiddingPackageApproval> findByCompanyIdAndBiddingPackageCodeAndStatusAndBpaStateNotInAndType
            (Long companyId, String biddingPackageCode, int status, Set<String> bpaState, String type);

    Optional<BiddingPackageApproval> findByCompanyIdAndBiddingPackageCodeAndVendorId(Long companyId, String biddingPackageCode, String vendorId);

    @Query(value = "SELECT bpa " +
            "from BiddingPackageApproval bpa " +
            "where bpa.companyId = :companyId " +
            "and bpa.biddingPackageCode = :biddingPackageCode " +
            "and bpa.status = :status " +
            "and ( bpa.bpaState = :bpaState or coalesce(:bpaState, '#') = '#') " +
            "and  (bpa.type = :type or coalesce(:type, '#') = '#') ")
    List<BiddingPackageApproval> filter(@Param("companyId") Long companyId,
                                        @Param("biddingPackageCode") String biddingPackageCode,
                                        @Param("status") int status,
                                        @Param("bpaState") String bpaState,
                                        @Param("type") String type);

    @Query(value = "SELECT bpa " +
            "from BiddingPackageApproval bpa " +
            "where bpa.companyId = :companyId " +
            "and bpa.biddingPackageCode = :biddingPackageCode " +
            " and bpa.status = :status " +
            " and (bpa.bpaState <> :bpaState or coalesce(:bpaState, '#') = '#') ")
    List<BiddingPackageApproval> filterForCancelEvaluation(@Param("companyId") Long companyId,
                                                           @Param("biddingPackageCode") String biddingPackageCode,
                                                           @Param("status") int status,
                                                           @Param("bpaState") String bpaState);

    Optional<BiddingPackageApproval> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status , Long id);

//    Optional<BiddingPackageApproval> findById(String uuid);
}
