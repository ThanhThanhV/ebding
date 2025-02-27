package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorPrequalificationForm;

public interface VendorPrequalificationFormRepo extends  BaseRepo<VendorPrequalificationForm, Long> {

    VendorPrequalificationForm findByTaxCode(String taxCode);
}
