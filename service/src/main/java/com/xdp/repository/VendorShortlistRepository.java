package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorShortlist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public interface VendorShortlistRepository extends BaseRepo<VendorShortlist, String> {
    Page<VendorShortlist> findByCompanyIdAndBiddingPackageCode(Long companyID, String biddingPackageCode, Pageable pageable);
}
