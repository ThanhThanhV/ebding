package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageItem;
import com.xdp.model.BiddingPackagePart;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface BpPartRepository extends BaseRepo<BiddingPackagePart, String> {
    List<BiddingPackagePart> findByCompanyIdAndBiddingPackageCodeAndStatus(Long companyId, String biddingPackageCode, int status);

    List<BiddingPackagePart> findByCompanyIdAndStateIn(Long companyId, Set<String> state);
    List<BiddingPackagePart> findByCompanyIdAndBiddingPackageCodeAndStateIn(Long companyId, String biddingPackageCode, Set<String> state);
}
