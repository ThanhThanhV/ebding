package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.HandleSituationDetail;
import com.xdp.model.HandleSituationVendor;
import org.hibernate.dialect.LobMergeStrategy;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HandleSituationVendorRepository extends BaseRepo<HandleSituationVendor, String> {
    List<HandleSituationVendor> findByCompanyIdAndHandleSituationLetterIdAndStatusAndCategoryCode
            (Long companyId, String handleSituationLetterId, int status, String categoryCode);

    List<HandleSituationVendor> findByCompanyIdAndHandleSituationLetterIdInAndStatusAndCategoryCode
            (Long companyId, List<String> handleSituationLetterId, int status, String categoryCode);

    @Query(value = "select hsv from  HandleSituationVendor hsv " +
            "where hsv.companyId = :company " +
            "and hsv.handleSituationLetterId in (:handlerSituationLetter) " +
            "and (hsv.categoryCode = :categoryCode OR COALESCE(:categoryCode, '#') = '#') " +
            "and hsv.status = :status " +
            "order by hsv.partCode asc")
    List<HandleSituationVendor> findByLetterAndCategory(Long company, List<String> handlerSituationLetter,
                                                                 String categoryCode, int status);

    @Query(value = "select hsv from  HandleSituationVendor hsv " +
            "where hsv.companyId = :company " +
            "and hsv.handleSituationLetterId in (:handlerSituationLetter) " +
            "and (hsv.categoryCode = :categoryCode OR COALESCE(:categoryCode, '#') = '#') " +
            "and hsv.status = :status " +
            "and hsv.negotiateInvitation = true " +
            "order by hsv.partCode asc")
    List<HandleSituationVendor> findByLetterAndCategoryAndNegotiateInvitation(Long company, List<String> handlerSituationLetter,
                                                        String categoryCode, int status);

//    TODO temp not check company id
    @Query(value = "SELECT hsv " +
            "FROM HandleSituationVendor hsv " +
            "where  " +
            " hsv.handleSituationLetterId in (:handlerSituationLetter) " +
            "and hsv.status = :status " +
            "and (hsv.categoryCode = :categoryCode OR COALESCE(:categoryCode, '#') = '#') " +
            "and hsv.negotiateInvitation = :negotiateInvitation ")
    List<HandleSituationVendor> findByLetterIdsAndCategory(List<String> handlerSituationLetter,
                                                           String categoryCode, int status, Boolean negotiateInvitation);

}
