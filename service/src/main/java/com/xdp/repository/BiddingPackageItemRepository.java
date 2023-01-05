package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BiddingPackageItemRepository extends BaseRepo<BiddingPackageItem, String> {
    Page<BiddingPackageItem> findByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode, Pageable pageable);

    List<BiddingPackageItem> findByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode);

    @Query(value = "select bpi " +
            "from BiddingPackageItem bpi " +
            "where bpi.companyId = :companyId " +
            "and bpi.vendorSelectionPlanId = :vendorSelectionPlanId " +
            "and (((lower(bpi.materialCode)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "or (lower(bpi.materialName) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#'))")
    List<BiddingPackageItem> findByCompanyIdAndVendorSelectionPlanId(@Param("companyId") Long companyId,
                                                                     @Param("vendorSelectionPlanId") String vendorSelectionPlanId,
                                                                     @Param("query") String query);
}
