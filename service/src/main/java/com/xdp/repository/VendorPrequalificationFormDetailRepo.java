package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorPFBusinessSector;
import com.xdp.model.VendorPrequalificationFormDetail;

import java.util.List;

public interface VendorPrequalificationFormDetailRepo extends BaseRepo<VendorPrequalificationFormDetail, Long> {

    List<VendorPrequalificationFormDetail> findAllByVendorPrequalificationFormIdAndCompanyId(Long id, Long cid);
}
