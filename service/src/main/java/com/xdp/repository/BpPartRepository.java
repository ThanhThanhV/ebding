package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageItem;
import com.xdp.model.BiddingPackagePart;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface BpPartRepository extends BaseRepo<BiddingPackagePart, String> {
    List<BiddingPackagePart> findByCompanyIdAndBiddingPackageCodeAndStatus(Long companyId, String biddingPackageCode, int status);
    @Query(value = "SELECT bpp " +
            "from BiddingPackagePart bpp " +
            "where bpp.companyId = :companyId " +
            "and bpp.biddingPackageCode = :biddingPackageCode " +
            "and (bpp.state in (:states) or COALESCE(:states, '#') = '#') " +
            "order by bpp.createDate DESC")
    List<BiddingPackagePart> getByCompanyIdAndBiddingPackageCodeAndStates(Long companyId, String biddingPackageCode, List<String> states);

    List<BiddingPackagePart> findByCompanyIdAndStateIn(Long companyId, Set<String> state);
    List<BiddingPackagePart> findByCompanyIdAndBiddingPackageCodeAndStateIn(Long companyId, String biddingPackageCode, Set<String> state);
}
