package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageItemQuotation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface BiddingPackageItemQuotationRepository extends BaseRepo<BiddingPackageItemQuotation, String> {
    List<BiddingPackageItemQuotation> findByItemIdInAndVendorIdAndReOffer(List<String> itemId, String vendorId, Integer reOffer);
    List<BiddingPackageItemQuotation> findByItemIdIn(List<String> itemId);

    List<BiddingPackageItemQuotation> findByVendorIdAndBiddingCode(String vendorId, String biddingId);
    List<BiddingPackageItemQuotation> findByVendorIdAndBiddingCodeAndReOffer(String vendorId, String biddingId, Integer reOffer);
    List<BiddingPackageItemQuotation> findByVendorIdInAndBiddingCode(List<String> vendorId, String biddingId);
    List<BiddingPackageItemQuotation> findByStateAndBiddingCode(String state, String biddingId);
    @Modifying
    void deleteByVendorIdAndStateAndItemIdInAndReOffer(String vendorId, String state, Set<String> itemId, Integer reOffer);
}
