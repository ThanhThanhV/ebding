package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorFinancialData;

import java.util.List;

public interface VendorFinancialDataRepo extends BaseRepo<VendorFinancialData, Long> {
    List<VendorFinancialData> findAllByVendorPrequalificationFormId(Long id);

    VendorFinancialData findByVendorPrequalificationFormIdAndCompanyId(Long id, Long cid);

}
