package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BiddingPackageItemRepository extends BaseRepo<BiddingPackageItem, String> {
    Page<BiddingPackageItem> findByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode, Pageable pageable);

    List<BiddingPackageItem> findByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode);

//    List<BiddingPackageItem> findByCompanyIdAndBiddingPackageCodeAndMaterialCodeAndItemNumber
//            (Long companyId, String biddingPackageCode, String materialCode, String itemNumber);
}
