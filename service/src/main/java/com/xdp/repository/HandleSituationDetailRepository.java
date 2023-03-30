package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.HandleSituationDetail;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HandleSituationDetailRepository extends BaseRepo<HandleSituationDetail, String> {
    List<HandleSituationDetail> findByCompanyIdAndHandleSituationLetterIdAndStatus
            (Long companyId, String handleSituationLetterId, int status);
}
