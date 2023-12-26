package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingCost;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;


@Repository
public interface BiddingCostRepository extends BaseRepo<BiddingCost, String> {
    @Modifying
    void deleteByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode);
}

