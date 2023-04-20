package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.HandleSituationDetail;
import com.xdp.model.HandleSituationVendor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HandleSituationDetailRepository extends BaseRepo<HandleSituationDetail, String> {
    List<HandleSituationDetail> findByCompanyIdAndHandleSituationLetterIdAndStatus
            (Long companyId, String handleSituationLetterId, int status);

    List<HandleSituationDetail> findByCompanyIdAndHandleSituationLetterIdInAndStatus
            (Long companyId, List<String> handleSituationLetterId, int status);

    @Query(value = "select hsd from HandleSituationDetail hsd " +
            "where hsd.companyId = :companyId " +
            "and hsd.handleSituationLetterId in (:handlerSituationLetterIds) " +
            "and (hsd.categoryCode = :categoryCode OR COALESCE(:categoryCode, '#') = '#') " +
            "and (hsd.handleSituationMethod = :method OR COALESCE(:method, '#') = '#') " +
            "and hsd.status = :status")
    List<HandleSituationDetail> findByLetterAndCategoryAndMethod(Long companyId, List<String> handlerSituationLetterIds,
                                                                 String categoryCode, String method, int status);
}
