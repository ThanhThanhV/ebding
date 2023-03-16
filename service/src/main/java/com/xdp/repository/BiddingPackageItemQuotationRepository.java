package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageItemQuotation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BiddingPackageItemQuotationRepository extends BaseRepo<BiddingPackageItemQuotation, String> {
//    Page<BiddingPackageItemQuotation> findByCompanyIdAndBiddingPackageCodeAndStatus(Long companyId, String biddingPackageCode, int status, Pageable pageable);
//    List<BiddingPackageItemQuotation> findByCompanyIdAndBiddingPackageCodeAndVendorIdAndStatus(Long companyId, String biddingPackageCode, String vendorId, int status);

    List<BiddingPackageItemQuotation> findByItemIdInAndVendorId(List<String> itemId, String vendorId);

    List<BiddingPackageItemQuotation> findByVendorIdAndBiddingCode(String vendorId, String biddingId);
}
