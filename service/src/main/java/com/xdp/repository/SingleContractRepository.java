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
import java.util.Set;


@Repository
public interface SingleContractRepository extends JpaRepository<SingleContract, String>, BaseRepo<SingleContract, String> {


    @Query(value = "select doc from SingleContract doc " +
            "where doc.biddingCode = :biddingCode " +
            "and doc.status = :status " +
            "and (lower(doc.partCode) like concat('%', lower(:partCode), '%') or COALESCE(:partCode, '#') = '#') ")
    List<SingleContract> findByBiddingCodeAndPartCode(String biddingCode, String partCode, Integer status);

//    @Query(value = "SELECT d " +
//            "from SingleContract d " +
//            "where ((lower(d.biddingCode) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
//            "and ((d.createDate BETWEEN :start AND :end)) " +
//            "and (d.biddingId IN :biddingIds OR COALESCE(:biddingIds, '#') = '#') " +
//            "and (d.typeDocument = :typeDocument OR COALESCE(:typeDocument, '#') = '#') " +
//            "and (d.createBy IN :users OR COALESCE(:users, '#') = '#') " +
//            "and (d.state IN :state OR COALESCE(:state, '#') = '#') " +
//            "and (d.biddingType IN :biddingType OR COALESCE(:biddingType, '#') = '#') " +
//            "and (d.biddingMethod IN :biddingMethod OR COALESCE(:biddingMethod, '#') = '#') " +
//            "order by d.createDate desc " +
//            "")
//    Page filterAndFind(String letter, Date start, Date end, Set<String> biddingIds ,
//                       String typeDocument, Set<String> users, Set<String> state,
//                       Set<String> biddingType, Set<String> biddingMethod, Pageable pageable);
}