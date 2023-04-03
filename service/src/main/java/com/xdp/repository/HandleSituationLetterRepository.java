package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.HandleSituationDetail;
import com.xdp.model.HandleSituationLetter;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HandleSituationLetterRepository  extends BaseRepo<HandleSituationLetter, String> {
    Optional<HandleSituationLetter> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);
    List<HandleSituationLetter> findByCompanyIdAndBiddingPackageCodeAndStatus
            (Long companyId, String biddingPackageCode, int status);

    HandleSituationLetter findTopByCompanyIdAndBiddingPackageCodeAndStatusOrderByCreateDateDesc(Long companyId, String biddingPackageCode, int status);

}
