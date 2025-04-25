package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Contract;
import com.xdp.model.CostEstimating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface ContractRepo extends BaseRepo<Contract, Long> {
    @Query(value = "select ce " +
            " from Contract ce " +
            " where ce.companyId = :companyId " +
            " and ( ce.state in (:state) or (coalesce(:state, '#') = '#') ) " +
            " and ( ce.biddingPackageId in (:biddingPackageId) or (coalesce(:biddingPackageId, '#') = '#') ) " +
            " and ( ce.vendorAId in (:vendorId) or (coalesce(:vendorId, '#') = '#') ) " +
            " and ( ce.contractNumber in (:contractNumber) or (coalesce(:contractNumber, '#') = '#') ) " +
            " and (lower(concat(coalesce(ce.contractName, ''), coalesce(ce.contractNumber, '')) )" +
            " like (concat('%', :search, '%')) " +
            " or coalesce(:search, '#') = '#') ")
    Page<Contract> search(@Param("companyId") Long companyId,
                          @Param("search") String search,
                          @Param("state") List<String> state,
                          @Param("biddingPackageId") List<String> biddingPackageId,
                          @Param("vendorId") List<String> vendorId,
                          @Param("contractNumber") List<String> contractNumber,
                          Pageable pageable);

    List<Contract> findAllByCompanyId(Long cid);
}
