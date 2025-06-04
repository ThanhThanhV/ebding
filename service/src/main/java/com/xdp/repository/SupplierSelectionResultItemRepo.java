package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SupplierSelectionResultItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplierSelectionResultItemRepo extends BaseRepo<SupplierSelectionResultItem, Long> {

    List<SupplierSelectionResultItem> findAllBySupplierSelectionResultId(Long id);

    List<SupplierSelectionResultItem> findAllByCompanyId(Long companyId);
    
    

}
