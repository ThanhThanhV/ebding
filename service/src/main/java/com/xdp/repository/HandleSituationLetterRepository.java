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

    List<HandleSituationLetter> findByCompanyIdAndBiddingPackageCodeAndStatusOrderByCreateDateDesc
            (Long companyId, String biddingPackageCode, int status);

    @Query(value = "select hsl " +
            "from HandleSituationLetter hsl " +
            "where hsl.companyId = :companyId " +
            "and hsl.biddingPackageCode = :biddingPackageCode " +
            "and hsl.status = :status " +
            "and ( hsl.state = :state or coalesce(:state, '#') = '#') " +
            "order by hsl.createDate desc")
    List<HandleSituationLetter> filter(Long companyId, String biddingPackageCode, int status, String state);
}
