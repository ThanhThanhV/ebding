package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingDocument;
import com.xdp.model.PolicyAndDeploy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface BiddingDocumentRepository extends JpaRepository<BiddingDocument, Long>, BaseRepo<BiddingDocument, Long> {
    Optional<BiddingDocument> findByBiddingIdAndBdStateInAndStatus(String biddingId, Set<String> state, Integer status);

    List<BiddingDocument> findAllByBiddingIdAndBdStateInAndStatus(String biddingId, Set<String> state, Integer status);


    Optional<BiddingDocument> findByBiddingCodeAndBdStateInAndStatus(String biddingCode, Set<String> state, Integer status);

    Optional<BiddingDocument> findByBiddingCodeAndBdStateNotIn(String biddingId, Set<String> state);
    Optional<BiddingDocument> findById(Long id);

    @Query(value = "SELECT bd " +
            "from BiddingDocument bd " +
            "where bd.typeDocument = :type " +
            "order by bd.createDate " +
            "DESC")
    List<BiddingDocument> findByType(String type);

    @Query(value = "SELECT DISTINCT d " +
            "from BiddingDocument d " +
            "left join Share s " +
            "on s.status = 1 and  ((d.id = cast(s.refId as long) and s.refType = 'BiddingDocument') or (d.biddingCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where d.companyId = :companyId " +
            "and (((lower(d.code) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "or ((lower(d.biddingCode) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#'))) " +
            "and ((d.createDate BETWEEN :start AND :end)) " +
            "and (d.biddingId IN :biddingIds OR COALESCE(:biddingIds, '#') = '#') " +
            "and (d.typeDocument = :typeDocument OR COALESCE(:typeDocument, '#') = '#') " +
            "and (d.createBy IN :users OR COALESCE(:users, '#') = '#') " +
            "and (d.bdState IN :state OR COALESCE(:state, '#') = '#') " +
            "and (d.biddingType IN :biddingType OR COALESCE(:biddingType, '#') = '#') " +
            "and (d.biddingMethod IN :biddingMethod OR COALESCE(:biddingMethod, '#') = '#') " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "       or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "       or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or d.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "order by d.createDate desc " +
            "")
    Page filterAndFind(Long companyId, String letter, Date start, Date end, Set<String> biddingIds,
                       String typeDocument, Set<String> users, Set<String> state,
                       Set<String> biddingType, Set<String> biddingMethod,
                       Integer full, List<String> userIds, List<String> groups, int follow, String orgId,
                       Pageable pageable);

    Optional<BiddingDocument> findByIdAndBdStateIn(Long id, Set<String> state);

    @Modifying
    @Query(value = "UPDATE BiddingDocument d " +
            "SET d.closedBiddingDate = :closedBiddingDate, d.openedBiddingDate = :openedBiddingDate " +
            "where d.biddingCode = :biddingCode and d.bdState <> 'CANCELED_EOFFICE' ")
    void updateOpenCloseBiddingDate(String biddingCode, Date closedBiddingDate, Date openedBiddingDate);

    Optional<BiddingDocument> findByCompanyIdAndStatusAndProcessInstanceId(Long cid , Integer status , Long id);

}