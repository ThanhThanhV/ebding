package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageItemQuotation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BiddingPackageItemQuotationRepository extends BaseRepo<BiddingPackageItemQuotation, String> {
    List<BiddingPackageItemQuotation> findByItemIdInAndVendorId(List<String> itemId, String vendorId);

    List<BiddingPackageItemQuotation> findByVendorIdAndBiddingCode(String vendorId, String biddingId);
    List<BiddingPackageItemQuotation> findByVendorIdInAndBiddingCode(List<String> vendorId, String biddingId);
    List<BiddingPackageItemQuotation> findByStateAndBiddingCode(String state, String biddingId);
}
