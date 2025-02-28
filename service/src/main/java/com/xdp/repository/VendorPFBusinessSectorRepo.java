package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorPFBusinessSector;

import java.util.List;

public interface VendorPFBusinessSectorRepo extends BaseRepo<VendorPFBusinessSector, Long> {

    List<VendorPFBusinessSector> findAllByVendorPrequalificationFormId(Long id);
}
