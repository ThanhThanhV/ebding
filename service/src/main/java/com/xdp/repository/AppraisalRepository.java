package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.AprraisalVendorSelectionPlan;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface AppraisalRepository extends BaseRepo<AprraisalVendorSelectionPlan, Long> {
    AprraisalVendorSelectionPlan findByCompanyIdAndIdAndStatus(Long companyId, Long id, Integer status);

    List<AprraisalVendorSelectionPlan> findByCompanyIdAndStatus(Long companyId, Integer status);

    AprraisalVendorSelectionPlan findByCompanyIdAndId(Long companyId, Long id);

}
