package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BidsOpenReport;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BidsOpenReportRepository extends BaseRepo<BidsOpenReport, String> {
    Optional<BidsOpenReport> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);
    boolean existsByCompanyIdAndBiddingPackageCodeAndTypeAndStatusAndStateNot
            (Long companyId, String biddingPackageCode, String type, int status, String state);
    Optional<BidsOpenReport> findByCompanyIdAndBiddingPackageCodeAndTypeAndStatus
            (Long companyId, String biddingPackageCode, String type, int status);
    List<BidsOpenReport> findAllByCompanyIdAndBiddingPackageCodeAndStatus
            (Long companyId, String biddingPackageCode, int status);

    @Query(value = "SELECT bor " +
            "FROM BidsOpenReport  bor " +
            "where bor.companyId = :companyId " +
            "and bor.biddingPackageCode = :biddingPackageCode " +
            "and bor.status = :status " +
            "and (bor.type = :type  or coalesce(:type, '#') = '#')")
    List<BidsOpenReport> filterByBiddingPackageAndType(@Param("companyId") Long companyId,
                                                       @Param("biddingPackageCode") String biddingPackageCode,
                                                       @Param("status") int status,
                                                       @Param("type") String type);

    @Query(value = "SELECT bor " +
            "FROM BidsOpenReport  bor " +
            "where bor.companyId = :companyId " +
            "and bor.biddingPackageCode = :biddingPackageCode " +
            "and bor.status = :status " +
            "and (bor.state = :state or coalesce(:state, '#') = '#') " +
            "and (bor.type in :type  or coalesce(:type, '#') = '#') " +
            "order by  bor.createDate desc ")
    List<BidsOpenReport> filterByBiddingPackageAndTypeV2(@Param("companyId") Long companyId,
                                                       @Param("biddingPackageCode") String biddingPackageCode,
                                                       @Param("status") int status,
                                                       @Param("type") List<String> type,
                                                       @Param("state") String state);

}
