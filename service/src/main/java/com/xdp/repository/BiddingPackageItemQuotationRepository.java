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
    List<BiddingPackageItemQuotation> findByItemIdInAndVendorIdAndReOffer(List<String> itemId, String vendorId, String reOffer);
    List<BiddingPackageItemQuotation> findByItemIdIn(List<String> itemId);

    List<BiddingPackageItemQuotation> findByVendorIdAndBiddingCode(String vendorId, String biddingId);
    List<BiddingPackageItemQuotation> findByVendorIdAndBiddingCodeAndReOffer(String vendorId, String biddingId, String reOffer);
    List<BiddingPackageItemQuotation> findByVendorIdInAndBiddingCode(List<String> vendorId, String biddingId);
    List<BiddingPackageItemQuotation> findByVendorIdInAndBiddingCodeAndTypeIn
            (List<String> vendorId, String biddingId, List<String> type);
    List<BiddingPackageItemQuotation> findByStateAndBiddingCode(String state, String biddingId);
    @Modifying
    void deleteByVendorIdAndStateAndItemIdInAndReOffer(String vendorId, String state, Set<String> itemId, String reOffer);
    List<BiddingPackageItemQuotation> findByItemIdInAndVendorIdAndReOfferAndType
            (List<String> itemId, String vendorId, String reOffer, String type);

    List<BiddingPackageItemQuotation> findByItemIdInAndVendorIdAndReOfferAndTypeAndPartCodeIn
            (List<String> itemId, String vendorId, String reOffer, String type, List<String> partCodes);

    List<BiddingPackageItemQuotation> findByBiddingCodeAndVendorIdAndReOfferAndType
            (String biddingPackageCode, String vendorId, String reOffer, String type);

    List<BiddingPackageItemQuotation> findByBiddingCodeAndTypeInAndStateAndReOffer
            (String biddingPackageCode, List<String> type, String state, String reOffer);

    List<BiddingPackageItemQuotation> findByVendorIdAndBiddingCodeAndPartCodeInAndType(
            String vendorId, String biddingId, Set<String> partCodes, String type);
}
