package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BiddingPackageRepository extends BaseRepo<BiddingPackage, String> {
    @Query(value = "select pa " +
            "from BiddingPackage pa " +
            "where pa.companyId = :companyId " +
            "  and pa.status = 1 " +
            "  and (((lower(pa.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(pa.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "  and (pa.state in (:state) or COALESCE(:state, '#') = '#') " +
            "  and (pa.biddingType in (:biddingType) or COALESCE(:biddingType, '#') = '#') " +
            "  and (pa.vendorSelectionMethod in (:vendorSelectionMethod) or COALESCE(:vendorSelectionMethod, '#') = '#') " +
            "  and (pa.contractType in (:contractType) or COALESCE(:contractType, '#') = '#') " +
            "  and (pa.biddingPackageType in (:biddingPackageType) or COALESCE(:biddingPackageType, '#') = '#') " +
            "order by pa.createDate desc")
    Page<BiddingPackage> filter(@Param("companyId") Long companyId, @Param("query") String query,
                                @Param("state") List<String> state, @Param("biddingType") List<String> biddingType,
                                @Param("vendorSelectionMethod") List<String> vendorSelectionMethod, @Param("contractType") List<String> contractType,
                                @Param("biddingPackageType") List<String> biddingPackageType, Pageable pageable);

    Optional<BiddingPackage> findByCompanyIdAndCodeAndStatus(Long companyId, String code, int status);
    Optional<BiddingPackage> findByCodeAndStatusAndStateIn(String code, int status, List<String> states);


    @Query(value = "select bp " +
            "from BiddingPackage bp " +
            "where bp.companyId = :companyId " +
            "  and bp.state = 'VENDOR_SELECTION_PLAN' " +
            "  and bp.status = 1 " +
            "  and code not in ( " +
            "    select bp.code " +
            "    from BiddingPackage bp " +
            "             join VendorSelectionPlan vsp " +
            "                  on bp.code = vsp.biddingPackageCode " +
            "    where bp.companyId = :companyId " +
            "      and bp.status = 1 " +
            "      and vsp.status = 1 " +
            "      and vsp.state <> 'CANCEL' " +
            ") " +
            "  and (((lower(bp.code)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "    or (lower(bp.name) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')) " +
            "order by bp.createDate desc "
    )
    Page<BiddingPackage> filterAvailableBiddingPackages
            (@Param("companyId") Long companyId, @Param("query") String query, Pageable pageable);
}
