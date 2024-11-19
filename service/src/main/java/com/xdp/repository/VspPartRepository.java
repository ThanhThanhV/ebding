package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorSelectionPlanPart;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface VspPartRepository extends BaseRepo<VendorSelectionPlanPart, String> {
    List<VendorSelectionPlanPart> findByCompanyIdAndVendorSelectionPlanId(Long companyId, Long vendorSelectionPlanId);
    List<VendorSelectionPlanPart> findByVendorSelectionPlanId(Long vendorSelectionPlanId);
    Optional<VendorSelectionPlanPart> findByCompanyIdAndVendorSelectionPlanIdAndPartCode
            (Long companyId, Long vendorSelectionPlanId, String partCode);
    List<VendorSelectionPlanPart> findByBiddingPackageCodeAndPartCodeIn(String biddingPackageCode, Set<String> partCodes);

    List<VendorSelectionPlanPart> findByBiddingPackageCodeAndCompanyIdAndStatus(String biddingPackageCode, Long companyId, Integer status);
//    @Query(value = "select vspp.biddingPackageCode " +
//            "from VendorSelectionPlanPart vspp " +
//            "where bpv.biddingPackageCode = :biddingPackageCode " +
//            "and bpv.status = :status " +
//            "and ( bpv.state in (:state) or coalesce(:state, '#') = '#') " +
//            "and ( bpv.situation =:situation or coalesce(:situation, '#') = '#') " +
//            "and ( bpv.situationState in (:situationState) or coalesce(:situationState, '#') = '#') " +
//            "and ( bpv.submitDate <= :toTime or coalesce(:toTime, '1970-01-01 17:01:14.0000000')  = '1970-01-01 17:01:14.0000000') ")
//    List<String> findBiddingPackageCodeByState(List<String> state);
}
