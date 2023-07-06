package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SingleContract;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface SingleContractRepository extends JpaRepository<SingleContract, String>, BaseRepo<SingleContract, String> {


    @Query(value = "select doc from SingleContract doc " +
            "where doc.biddingCode = :biddingCode " +
            "and doc.status = :status " +
            "and (lower(doc.partCode) like concat('%', lower(:partCode), '%') or COALESCE(:partCode, '#') = '#') ")
    List<SingleContract> findByBiddingCodeAndPartCode(String biddingCode, String partCode, Integer status);

    List<SingleContract> findByBiddingCodeAndOrderTypeAndContractType(String biddingCode, String orderType, String contractType);

    List<SingleContract> findByBiddingCodeAndStateIn(String biddingCode, Set<String> state);

    List<SingleContract> findByBiddingCodeAndStateInAndVendorCodeAndActive(String biddingCode, Set<String> state, String vendorCode, Boolean active);

    List<SingleContract> findByBiddingCodeAndStatus(String biddingCode, Integer status);

    Optional<SingleContract> findByPoCodeAndStatus(String biddingCode, Integer status);
    List<SingleContract> findByContractNumberAndActive(String contractNumber, Boolean active);
    List<SingleContract> findByBiddingCodeAndActive(String biddingCode, Boolean active);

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
            "and (d.state IN :state OR COALESCE(:state, '#') = '#') " +
            "and (d.syncStatus IN :syncStatus OR COALESCE(:syncStatus, '#') = '#') " +
            "and (d.syncEPOStatus IN :syncStatus OR COALESCE(:syncStatus, '#') = '#') " +
            "and (d.versionBidding = :versionBidding OR COALESCE(:versionBidding, '#') = '#') " +
            "order by d.createDate desc " +
            "")
    Page filterAndFind(String letter, Date start, Date end, Set<String> state, String character, String versionBidding, Set<String> syncStatus, Pageable pageable);
}