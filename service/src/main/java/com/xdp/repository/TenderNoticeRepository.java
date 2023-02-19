package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.TenderNotice;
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
public interface TenderNoticeRepository extends JpaRepository<TenderNotice, String>, BaseRepo<TenderNotice, String> {
    @Query(value = "SELECT bd " +
            "from TenderNotice bd " +
            "order by bd.createDate " +
            "DESC")
    List<TenderNotice> findByTypeValue();

    Optional<TenderNotice> findByIdAndStatusIn(String biddingId, Set<Integer> status);

    Optional<TenderNotice> findByBiddingIdAndStatusIn(String biddingId, Set<Integer> status);

    @Query(value = "SELECT d " +
            "from TenderNotice d " +
            "where " +
            "((lower(d.noticeTitle) like concat ('%', lower(:noticeTitle), '%') or COALESCE(:noticeTitle, '#') = '#') " +
            "or (lower(d.code) like concat ('%', lower(:noticeTitle), '%') or COALESCE(:noticeTitle, '#') = '#') " +
            "or (lower(d.biddingName) like concat ('%', lower(:noticeTitle), '%') or COALESCE(:noticeTitle, '#') = '#'))" +
            "and (d.createDate BETWEEN :start AND :end) " +
            "and (d.postDate BETWEEN :startPost AND :endPost) " +
            "and (d.biddingId IN :biddingIds OR COALESCE(:biddingIds, '#') = '#') " +
            "and (d.status IN :status OR COALESCE(:status, 9) = 9) " +
            "order by d.createDate desc " +
            "")
    Page filterAndFind(String noticeTitle, Date start, Date end,
                       Date startPost, Date endPost,
                       Set<String> biddingIds, Set<Integer> status, Pageable pageable);

    @Query(value = "SELECT d " +
            "from TenderNotice d " +
            "where " +
            "((lower(d.noticeTitle) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
                "or (lower(d.code) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
                "or (lower(d.biddingName) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "and (d.createDate BETWEEN :start AND :end) " +
            "and (d.biddingId IN :biddingIds OR COALESCE(:biddingIds, '#') = '#') " +
            "and (d.status IN :status OR COALESCE(:status, 9) = 9) " +
            "order by d.createDate desc " +
            "")
    Page filterAndFindWithoutPostDate(String letter, Date start, Date end,
                                      Set<String> biddingIds, Set<Integer> status,
                                      Pageable pageable);

    @Query(value = "SELECT d " +
            "from TenderNotice d " +
            "order by d.createDate desc " +
            "")
    Page getBiddingPackageByUser(Long cid, String uid, Pageable pageable);
}