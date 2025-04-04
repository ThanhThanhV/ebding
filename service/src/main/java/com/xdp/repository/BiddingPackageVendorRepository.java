package com.xdp.repository;

import com.xdp.dto.report_dto.contractor.VendorReportFilter;
import com.xdp.dto.report_dto.contractor.VendorReportResponse;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageVendor;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface BiddingPackageVendorRepository extends BaseRepo<BiddingPackageVendor, String> {
    Page<BiddingPackageVendor> findByBiddingPackageCodeAndStatus(String biddingPackageCode, Integer status, Pageable pageable);

    Optional<BiddingPackageVendor> findByBiddingPackageCodeAndCode(String biddingPackageCode, String vendorCode);

    Optional<BiddingPackageVendor> findByBiddingPackageCodeAndCodeAndState(String biddingPackageCode, String vendorCode, String state);

    Optional<BiddingPackageVendor> findTopByBiddingPackageCodeAndCodeAndStateIn(String biddingPackageCode, String vendorCode, Set<String> states);

    List<BiddingPackageVendor> findByBiddingPackageCodeAndIdNotIn(String biddingPackageCode, List<String> ids);

    List<BiddingPackageVendor> findByBiddingPackageCodeIn(Set<String> biddingPackageCode);

    List<BiddingPackageVendor> findByBiddingPackageCodeInOrderByCreateDateAsc(Set<String> biddingPackageCode);

    @Query(value = "select bpv " +
            "from BiddingPackageVendor bpv " +
            "where bpv.biddingPackageCode = :biddingPackageCode " +
            "and bpv.status = :status " +
            "and ( bpv.state in (:state) or coalesce(:state, '#') = '#') " +
            "and ( bpv.situation =:situation or coalesce(:situation, '#') = '#') " +
            "and ( bpv.situationState in (:situationState) or coalesce(:situationState, '#') = '#') " +
            "and ( bpv.submitDate <= :toTime or coalesce(:toTime, '1970-01-01 17:01:14.0000000')  = '1970-01-01 17:01:14.0000000') ")
    Page<BiddingPackageVendor> filterByBiddingPackage(@Param("biddingPackageCode") String biddingPackageCode,
                                                      @Param("status") int status,
                                                      @Param("state") List<String> state,
                                                      @Param("toTime") Date toTime,
                                                      @Param("situation") String situation,
                                                      @Param("situationState") List<String> situationState,
                                                      Pageable pageable);

    @Query(value = "select bpv " +
            "from BiddingPackageVendor bpv join BiddingPackageLetterVendor bplv " +
            "on bpv.id = bplv.biddingPackageVendorId " +
            "where bpv.companyId = :companyId " +
            "and bplv.biddingPackageLetterId = :biddingPackageLetterId " +
            "and bpv.status = 1 " +
            "and bplv.status = 1 ")
    List<BiddingPackageVendor> filterByBiddingPackageLetter(@Param("companyId") Long companyId,
                                                            @Param("biddingPackageLetterId") Long biddingPackageLetterId);

    List<BiddingPackageVendor> findAllByCompanyIdAndIdInAndStatus(Long companyId, Set<String> ids, int status);

    boolean existsByBiddingPackageCodeAndCodeAndStatus(String biddingPackageCode, String vendorCode, int Status);

    boolean existsByBiddingPackageCodeAndTaxIdentificationNumberAndStatus(String biddingPackageCode, String taxIdentificationNumber, int Status);

    boolean existsByBiddingPackageCodeAndEmailAndStatus(String biddingPackageCode, String email, int Status);

    Optional<BiddingPackageVendor> findByBiddingPackageCodeAndStateInAndUserId(String biddingPackageCode, List<String> states, String userId);

    List<BiddingPackageVendor> findByBiddingPackageCodeAndEmailAndStatus(String biddingPackageCode, String email, int Status);

    Optional<BiddingPackageVendor> findByBiddingPackageCodeAndEmailAndStateInAndStatus(
            String biddingPackageCode, String email, List<String> states, int Status);

    @Query(value = "select distinct bpv " +
            "from BiddingPackageVendor bpv " +
            "where bpv.companyId = :companyId " +
            " and bpv.biddingPackageCode = :biddingPackageCode " +
            "  and bpv.status = 1 " +
            "  and bpv.state in (:state) " +
            "  and ((bpv.submitDate <= :toTime or coalesce(:toTime, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            "    or (bpv.boughtDate <= :toTime or coalesce(:toTime, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000')) ")
    List<BiddingPackageVendor> filterByMilestone(@Param("companyId") Long companyId,
                                                 @Param("biddingPackageCode") String biddingPackageCode,
                                                 @Param("state") List<String> state,
                                                 @Param("toTime") Date toTime);

    @Query(value = "select distinct bpv " +
            "from BiddingPackageVendor bpv " +
            "where bpv.companyId = :companyId " +
            " and bpv.biddingPackageCode = :biddingPackageCode " +
            "  and bpv.status = 1 " +
            "  and bpv.state in (:state) ")
    List<BiddingPackageVendor> filterByMilestoneAfterClose(@Param("companyId") Long companyId,
                                                           @Param("biddingPackageCode") String biddingPackageCode,
                                                           @Param("state") List<String> state);

    List<BiddingPackageVendor> findByBiddingPackageCodeAndCodeInAndStatus(String biddingPackageCode, List<String> vendorCodes, int status);

    List<BiddingPackageVendor> findByBiddingPackageCodeAndStatus(String biddingPackageCode, int status);

    List<BiddingPackageVendor> findByTaxIdentificationNumberAndStateInAndStatus(String taxIdentificationNumber, List<String> states, int status);

    List<BiddingPackageVendor> findByBiddingPackageCodeAndTaxIdentificationNumberAndStateInAndStatus(String biddingPackageCode, String taxIdentificationNumber, List<String> states, int status);

    @Query(value = "select bpv " +
            "from BiddingPackageVendor bpv " +
            "where bpv.biddingPackageCode = :biddingPackageCode " +
            "and bpv.status = :status " +
            "and ( bpv.state in (:state) or coalesce(:state, '#') = '#') " +
            "and ( bpv.situation =:situation or coalesce(:situation, '#') = '#') " +
            "and ( bpv.situationState in (:situationState) or coalesce(:situationState, '#') = '#') " +
            "and ( bpv.submitDate <= :toTime or coalesce(:toTime, '1970-01-01 17:01:14.0000000')  = '1970-01-01 17:01:14.0000000') ")
    List<BiddingPackageVendor> filterByBiddingPackage2(@Param("biddingPackageCode") String biddingPackageCode,
                                                       @Param("status") int status,
                                                       @Param("state") List<String> state,
                                                       @Param("situation") String situation,
                                                       @Param("situationState") List<String> situationState,
                                                       @Param("toTime") Date toTime);

    List<BiddingPackageVendor> findByCompanyIdAndBiddingPackageCodeAndCodeInAndStatus
            (Long companyId, String biddingPackageCode, List<String> codes, int status);

    List<BiddingPackageVendor> findByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode);


    @Query(value = "select bpv " +
            "from BiddingPackageVendor bpv " +
            "where bpv.companyId = :companyId " +
            " and bpv.biddingPackageCode = :biddingPackageCode " +
            "  and bpv.status = 1 " +
            "  and bpv.state != 'REJECTED'" +
            " and bpv.state != 'NO_CONTRACTOR' ")
    List<BiddingPackageVendor> findByCompanyIdAndBiddingPackageCodeAndStatus(@Param("companyId") Long companyId,
                                                                             @Param("biddingPackageCode") String biddingPackageCode);

    @Query(value = "select distinct bpv " +
            "from BiddingPackageVendor bpv " +
            "where bpv.companyId = :companyId " +
            " and bpv.biddingPackageCode = :biddingPackageCode " +
            "  and bpv.status = 1 " +
            "  and bpv.state in (:state) " +
            "  and bpv.situationState in (:situationState) ")
    List<BiddingPackageVendor> getAllForReOffer(@Param("companyId") Long companyId,
                                                 @Param("biddingPackageCode") String biddingPackageCode,
                                                 @Param("state") List<String> state,
                                                 @Param("situationState") List<String> situationState);

    List<BiddingPackageVendor> findAllByBiddingPackageCode(String biddingPackageCode);

    Optional<BiddingPackageVendor> findByBiddingPackageCode(String biddingPackageCode);

    Optional<BiddingPackageVendor> findByBiddingPackageCodeAndStateAndStatus(String biddingCode, String state, Integer status);

    @Query("select bpv from BiddingPackageVendor bpv " +
            "join BiddingPackage bp on bpv.biddingPackageCode = bp.code " +
            "join PurchaseRequisition pr on bp.divisionRefNos = pr.divisionRefNo " +
            "where pr.divisionRefNo = :#{#filter.divisionRefNos}")
    List<BiddingPackageVendor> getVendorReport(VendorReportFilter filter);
}