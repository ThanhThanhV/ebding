package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingDecisionNote;
import com.xdp.model.Document;
import com.xdp.model.RequestHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface RequestHistoryRepository extends BaseRepo<RequestHistory, String> {
    @Query(value = "select doc from RequestHistory doc " +
            "where doc.refType = :refType " +
            "and doc.refId = :refId " +
            "and doc.status = :status " +
            "order by doc.createDate desc ")
    Page<RequestHistory> findByRefTypeAndRefIdAndStatus(String refType, String refId, Integer status, Pageable pageable);

    RequestHistory findTopByCompanyIdAndRefTypeAndRefIdAndStateInAndStatusOrderByCreateDateDesc(
            Long companyId, String refType, String refId, List<String> state, Integer status);

    RequestHistory findTopByCompanyIdAndRefSessionAndStatusOrderByCreateDateDesc(
            Long companyId, String refSession, Integer status);

    RequestHistory findTopByCompanyIdAndRefTypeAndRefIdAndTypeAndStateNotInOrderByCreateDateDesc(
            Long companyId, String refType, String refId, String type, List<String> states);
}