package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.HandleSituationVendor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HandleSituationVendorRepository extends BaseRepo<HandleSituationVendor, String> {
    List<HandleSituationVendor> findByCompanyIdAndHandleSituationLetterIdAndStatusAndCategoryCode
            (Long companyId, String handleSituationLetterId, int status, String categoryCode);
}
