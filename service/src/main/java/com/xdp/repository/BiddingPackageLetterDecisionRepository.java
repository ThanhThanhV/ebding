package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageLetterDecision;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BiddingPackageLetterDecisionRepository extends BaseRepo<BiddingPackageLetterDecision, String> {
    @Modifying
    void deleteByBiddingPackageLetterId(String biddingId);

    List<BiddingPackageLetterDecision> findByBiddingPackageLetterIdAndStatus(String biddingId, Integer status);
}
