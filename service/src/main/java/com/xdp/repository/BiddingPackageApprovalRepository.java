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
public interface BiddingPackageApprovalRepository extends BaseRepo<BiddingPackageApproval, String> {
    Optional<BiddingPackageApproval> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);

    Optional<BiddingPackageApproval> findByCompanyIdAndBiddingPackageCodeAndStatusAndStateNotInAndType
            (Long companyId, String biddingPackageCode, int status, Set<String> state, String type);

    @Query(value = "SELECT bpa " +
            "from BiddingPackageApproval bpa " +
            "where bpa.companyId = :companyId " +
            "and bpa.biddingPackageCode = :biddingPackageCode " +
            "and bpa.status = :status " +
            "and ( bpa.state = :state or coalesce(:state, '#') = '#') " +
            "and  (bpa.type = :type or coalesce(:type, '#') = '#') ")
    List<BiddingPackageApproval> filter(@Param("companyId") Long companyId,
                                        @Param("biddingPackageCode") String biddingPackageCode,
                                        @Param("status") int status,
                                        @Param("state") String state,
                                        @Param("type") String type);

    @Query(value = "SELECT bpa " +
            "from BiddingPackageApproval bpa " +
            "where bpa.companyId = :companyId " +
            "and bpa.biddingPackageCode = :biddingPackageCode " +
            " and bpa.status = :status " +
            " and (bpa.state <> :state or coalesce(:state, '#') = '#') ")
    List<BiddingPackageApproval> filterForCancelEvaluation(@Param("companyId") Long companyId,
                                                           @Param("biddingPackageCode") String biddingPackageCode,
                                                           @Param("status") int status,
                                                           @Param("state") String state);
}
