package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.TenderNoticePortal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface TenderNoticePortalRepo extends BaseRepo<TenderNoticePortal, String> {
    boolean existsByCompanyIdAndBiddingCode(Long companyId, String biddingCode);

    List<TenderNoticePortal> findByCompanyId(Long cid);

    @Query(value = "SELECT d " +
            "from TenderNoticePortal d " +
            "where d.companyId = :companyId and ((lower(d.noticeTitle) like concat ('%', lower(:search), '%') or COALESCE(:search, '#') = '#') " +
            "or (lower(d.biddingName) like concat ('%', lower(:search), '%') or COALESCE(:search, '#') = '#')) " +
            "order by d.createDate desc ")
    Page<TenderNoticePortal> filter(Long companyId, String search, Pageable pageable);
}
