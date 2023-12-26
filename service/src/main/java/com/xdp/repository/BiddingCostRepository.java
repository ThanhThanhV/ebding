package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingCost;
import com.xdp.model.BiddingPackage;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface BiddingCostRepository extends BaseRepo<BiddingCost, String> {
    @Modifying
    void deleteByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode);

    List<BiddingCost> findByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode);
}

