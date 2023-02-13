package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.TenderNotice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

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

    List<TenderNotice> findByBiddingId(String biddingId);

    Optional<TenderNotice> findByBiddingIdAndStatusIn(String biddingId, Set<Integer> status);
}