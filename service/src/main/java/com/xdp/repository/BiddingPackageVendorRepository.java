package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.Document;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface BiddingPackageVendorRepository extends BaseRepo<BiddingPackageVendor, String> {
    Page<BiddingPackageVendor> findByBiddingPackageCodeAndStatus(String biddingPackageCode, Integer status, Pageable pageable);
    Optional<BiddingPackageVendor> findByBiddingPackageCodeAndCode(String biddingPackageCode, String vendorCode);
    Optional<BiddingPackageVendor> findByBiddingPackageCodeAndCodeAndState(String biddingPackageCode, String vendorCode, String state);

    List<BiddingPackageVendor> findByBiddingPackageCodeAndIdNotIn(String biddingPackageCode, List<String> ids);

    List<BiddingPackageVendor> findByBiddingPackageCodeIn(Set<String> biddingPackageCode);

    @Query(value = "select bpv " +
            "from BiddingPackageVendor bpv " +
            "where bpv.biddingPackageCode = :biddingPackageCode " +
            "and bpv.status = :status " +
            "and ( bpv.state in (:state) or coalesce(:state, '#') = '#')")
    Page<BiddingPackageVendor> filterByBiddingPackage(@Param("biddingPackageCode") String biddingPackageCode,
                                                      @Param("status") int status,
                                                      @Param("state") List<String> state,
                                                      Pageable pageable);

    @Query(value = "select bpv " +
            "from BiddingPackageVendor bpv join BiddingPackageLetterVendor bplv " +
            "on bpv.id = bplv.biddingPackageVendorId " +
            "where bpv.companyId = :companyId " +
            "and bplv.biddingPackageLetterId = :biddingPackageLetterId " +
            "and bpv.status = 1 " +
            "and bplv.status = 1 ")
    List<BiddingPackageVendor> filterByBiddingPackageLetter(@Param("companyId") Long companyId,
                                                            @Param("biddingPackageLetterId") String biddingPackageLetterId);

    List<BiddingPackageVendor> findAllByCompanyIdAndIdInAndStatus(Long companyId, Set<String> ids, int status);

    @Query(value = "select bpv " +
            "from BiddingPackageVendor bpv " +
            "where bpv.companyId = :companyId " +
            "and bpv.biddingPackageCode = :biddingPackageCode " +
            "and bpv.state = 'APPROVED' " +
            "and bpv.status = 1 ")
    List<BiddingPackageVendor> filterDocumentSentVendors(@Param("companyId") Long companyId,
                                                          @Param("biddingPackageCode") String biddingPackageCode);
}