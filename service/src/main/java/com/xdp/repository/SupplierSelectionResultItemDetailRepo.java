package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SupplierSelectionResultItemDetail;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplierSelectionResultItemDetailRepo extends BaseRepo<SupplierSelectionResultItemDetail, String> {

    List<SupplierSelectionResultItemDetail> findAllByResultItemId(String id);

    List<SupplierSelectionResultItemDetail> findAllByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode);

    void deleteAllByResultItemId(String id);
}
