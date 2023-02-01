package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingDocument;
import com.xdp.model.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface BiddingDocumentRepository extends JpaRepository<BiddingDocument, String>, BaseRepo<BiddingDocument, String> {
    Optional<BiddingDocument> findByBiddingIdAndStateIn(String biddingId, Set<String> state);

    @Query(value = "SELECT bd " +
            "from BiddingDocument bd " +
            "where bd.typeDocument = :type " +
            "order by bd.createDate " +
            "DESC")
    List<BiddingDocument> findByType(String type);

    @Query(value = "SELECT d " +
            "from BiddingDocument d " +
            "where ((lower(d.code) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "and ((d.createDate BETWEEN :start AND :end)) " +
            "and (d.biddingDocumentName = :biddingDocumentName or COALESCE(:biddingDocumentName, 0) = 0) " +
            "and (:typeDocument IS NULL OR d.typeDocument = :typeDocument ) " +
            "and (d.createBy IS NULL OR d.createBy IN :users) " +
            "and (d.state IS NULL OR d.state IN :state) " +
            "and (d.biddingType IS NULL OR d.biddingType IN :biddingType ) " +
            "and (d.biddingMethod IS NULL OR d.biddingMethod IN :biddingMethod) " +
            "order by d.createDate desc " +
            "")
    Page filterAndFind(String letter, Date start, Date end, String biddingDocumentName,
                                        String typeDocument, Set<String> users, Set<String> state,
                                        Set<String> biddingType, Set<String> biddingMethod, Pageable pageable);

    Optional<BiddingDocument> findByIdAndStateIn(String id, Set<String> state);
}