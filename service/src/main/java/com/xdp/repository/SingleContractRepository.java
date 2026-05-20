package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SingleContract;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface SingleContractRepository extends JpaRepository<SingleContract, Long>, BaseRepo<SingleContract, Long> {

    List<SingleContract> findByCompanyIdAndStatus(Long companyId, Integer status);

    List<SingleContract> findByCompanyIdAndBiddingCodeAndContractStateInAndVendorCodeAndActive(Long cid, String biddingCode, Set<String> state, String vendorCode, Boolean active);

    Optional<SingleContract> findByCompanyIdAndPoCodeAndStatus(Long cid, String biddingCode, Integer status);
//    Optional<SingleContract> findById(Long id);
//    Optional<SingleContract> deleteById(Long id);
    @Query(value = "SELECT d from SingleContract d where d.companyId = :cid and d.contractNumber = :contractNumber and d.active = :active")
    List<SingleContract> findByCompanyIdAndContractNumberAndActive(
            @Param("cid") Long cid,
            @Param("contractNumber") String contractNumber,
            @Param("active") Boolean active);
    List<SingleContract> findByCompanyIdAndBiddingCodeAndActive(Long cid, String biddingCode, Boolean active);

    @Query(value = "SELECT d " +
            "from SingleContract d " +
            "where (((lower(d.biddingCode) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "   OR (lower(d.biddingName) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "and (((lower(d.biddingCode) like concat ('%', lower(:character), '%') or COALESCE(:character, '#') = '#')) " +
            "   OR (lower(d.biddingName) like concat ('%', lower(:character), '%') or COALESCE(:character, '#') = '#')" +
            "   OR (lower(d.contractNumber) like concat ('%', lower(:character), '%') or COALESCE(:character, '#') = '#')" +
            "   OR (lower(d.contractNumber) like concat ('%', lower(:character), '%') or COALESCE(:character, '#') = '#')" +
            "   OR (lower(d.contractName) like concat ('%', lower(:character), '%') or COALESCE(:character, '#') = '#')" +
            "   OR (lower(d.poCode) like concat ('%', lower(:character), '%') or COALESCE(:character, '#') = '#')" +
            ") " +
            "and ((d.createDate BETWEEN :start AND :end)) " +
            "and (d.companyId = :companyId) " +
            "and (d.contractState IN :state OR COALESCE(:state, '#') = '#') " +
            "and ((d.syncStatus IN :syncStatus OR COALESCE(:syncStatus, '#') = '#') " +
            "or (d.syncEPOStatus IN :syncStatusPO OR COALESCE(:syncStatus, '#') = '#')) " +
            "and (d.versionBidding = :versionBidding OR COALESCE(:versionBidding, '#') = '#') " +
            "order by d.createDate desc " +
            "")
    Page filterAndFindFail(Long companyId, String letter, Instant start, Instant end, Set<String> state, String character, String versionBidding, Set<String> syncStatus, Set<String> syncStatusPO, Pageable pageable);

    @Query(value = "SELECT DISTINCT d " +
            "from SingleContract d " +
            "left join Share s " +
            "on s.status = 1 and  ((d.id = cast(s.refId as long) and s.refType = 'SingleContract') or (d.biddingCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where d.biddingCode IN :biddingCode OR COALESCE(:biddingCode, '#') = '#' " +
            "and (((lower(d.biddingCode) like concat ('%', lower(:character), '%') or COALESCE(:character, '#') = '#')) " +
            "   OR (lower(d.biddingName) like concat ('%', lower(:character), '%') or COALESCE(:character, '#') = '#')" +
            "   OR (lower(d.contractNumber) like concat ('%', lower(:character), '%') or COALESCE(:character, '#') = '#')" +
            "   OR (lower(d.contractNumber) like concat ('%', lower(:character), '%') or COALESCE(:character, '#') = '#')" +
            "   OR (lower(d.contractName) like concat ('%', lower(:character), '%') or COALESCE(:character, '#') = '#')" +
            "   OR (lower(d.poCode) like concat ('%', lower(:character), '%') or COALESCE(:character, '#') = '#')" +
            ") " +
            "and ((d.createDate BETWEEN :start AND :end)) " +
            "and (d.companyId = :companyId) " +
            "and (d.contractState IN :state OR COALESCE(:state, '#') = '#') " +
            "and (d.syncStatus IN :syncStatus OR COALESCE(:syncStatus, '#') = '#') " +
            "and (d.syncEPOStatus IN :syncStatusPO OR COALESCE(:syncStatusPO, '#') = '#') " +
            "and (d.versionBidding = :versionBidding OR COALESCE(:versionBidding, '#') = '#') " +
            "and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "      or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "      or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or d.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "or (:follow = 1 and :biddingPackageCode is not null and d.biddingCode in (:biddingPackageCode))" +
            "order by d.createDate desc " +
            "")
    Page filterAndFindSuccess(Long companyId, Set<String> biddingCode, Instant start, Instant end, Set<String> state, String character,
                              String versionBidding, Set<String> syncStatus, Set<String> syncStatusPO,
                              Integer full,
                              List<String> userIds,
                              List<String> groups,
                              int follow,
                              String orgId,
                              List<String> biddingPackageCode,
                              Pageable pageable);

    Optional<SingleContract> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status, Long pid);
}