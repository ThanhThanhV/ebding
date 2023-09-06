package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.HandleSituationDetail;
import com.xdp.model.HandleSituationVendor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface HandleSituationDetailRepository extends BaseRepo<HandleSituationDetail, String> {
    List<HandleSituationDetail> findByCompanyIdAndHandleSituationLetterIdAndStatus
            (Long companyId, String handleSituationLetterId, int status);

    List<HandleSituationDetail> findByCompanyIdAndHandleSituationLetterIdInAndStatus
            (Long companyId, List<String> handleSituationLetterId, int status);

//    TODO temp not check company id cid
    @Query(value = "select hsd from HandleSituationDetail hsd " +
            "where " +
            " hsd.handleSituationLetterId in (:handlerSituationLetterIds) " +
            "and (hsd.categoryCode = :categoryCode OR COALESCE(:categoryCode, '#') = '#') " +
            "and (hsd.handleSituationMethod IN :methods OR COALESCE(:methods, '#') = '#') " +
            "and hsd.status = :status")
    List<HandleSituationDetail> findByLetterAndCategoryAndMethods(List<String> handlerSituationLetterIds,
                                                                  String categoryCode, Set<String> methods, int status);
}
