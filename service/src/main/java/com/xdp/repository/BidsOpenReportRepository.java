package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BidsOpenReport;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BidsOpenReportRepository extends BaseRepo<BidsOpenReport, Long> {
    Optional<BidsOpenReport> findByCompanyIdAndIdAndStatus(
            @Param("companyId") Long companyId,
            @Param("Id") Long id,
            @Param("status") int status);

    boolean existsByCompanyIdAndBiddingPackageCodeAndTypeAndStatusAndBorStateNot(
            @Param("companyId") Long companyId,
            @Param("biddingPackageCode") String biddingPackageCode,
            @Param("type") String type,
            @Param("status") int status,
            @Param("borState") String borState);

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
            "and (bor.borState = :borState or coalesce(:borState, '#') = '#') " +
            "and (bor.type in :type  or coalesce(:type, '#') = '#') " +
            "order by bor.createDate desc ")
    List<BidsOpenReport> filterByBiddingPackageAndTypeV2(@Param("companyId") Long companyId,
                                                         @Param("biddingPackageCode") String biddingPackageCode,
                                                         @Param("status") int status,
                                                         @Param("type") List<String> type,
                                                         @Param("borState") String borState);

    Optional<BidsOpenReport> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status, Long pid);

    Optional<BidsOpenReport> findByCompanyIdAndBiddingPackageCodeAndStatus(Long cid, String bpCode, Integer status);
}
