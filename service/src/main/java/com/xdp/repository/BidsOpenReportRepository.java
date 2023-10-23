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
    Optional<BidsOpenReport> findByCompanyIdAndIdAndStatus(
            @Param("companyId") Long companyId,
            @Param("id") String id,
            @Param("status") int status);

    boolean existsByCompanyIdAndBiddingPackageCodeAndTypeAndStatusAndStateNot(
            @Param("companyId") Long companyId,
            @Param("biddingPackageCode") String biddingPackageCode,
            @Param("type") String type,
            @Param("status") int status,
            @Param("state") String state);

    Optional<BidsOpenReport> findByCompanyIdAndBiddingPackageCodeAndTypeAndStatus(
            @Param("companyId") Long companyId,
            @Param("biddingPackageCode") String biddingPackageCode,
            @Param("type") String type,
            @Param("status") int status);

    List<BidsOpenReport> findAllByCompanyIdAndBiddingPackageCodeAndStatus(
            @Param("companyId") Long companyId,
            @Param("biddingPackageCode") String biddingPackageCode,
            @Param("status") int status);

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
            "FROM BidsOpenReport bor " +
            "where bor.companyId = :companyId " +
            "and bor.biddingPackageCode = :biddingPackageCode " +
            "and bor.status = :status " +
            "and (bor.state = :state or coalesce(:state, '#') = '#') " +
            "and (bor.type in :type  or coalesce(:type, '#') = '#') " +
            "order by bor.createDate desc ")
    List<BidsOpenReport> filterByBiddingPackageAndTypeV2(@Param("companyId") Long companyId,
                                                         @Param("biddingPackageCode") String biddingPackageCode,
                                                         @Param("status") int status,
                                                         @Param("type") List<String> type,
                                                         @Param("state") String state);

}
