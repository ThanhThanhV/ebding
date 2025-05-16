package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Contract;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ContractRepo extends BaseRepo<Contract, Long> {
    @Query(value = "select ce " +
            " from Contract ce " +
            " where ce.companyId = :companyId " +
            " and ( " +
            "     (lower(coalesce(ce.state, '')) like concat('%', lower(:state), '%') " +
            "     or lower(concat(coalesce(ce.contractName, ''), coalesce(ce.contractNumber, ''))) like concat('%', lower(:search), '%') " +
            "     or coalesce(:search, '#') = '#') " +
            " ) " +
            " and ( ce.biddingPackageId in (:biddingPackageIds) or coalesce(:biddingPackageIds, '#') = '#') " +
            " and ( ce.vendorId in (:vendorIds) or coalesce(:vendorIds, '#') = '#') " +
            " and ( ce.contractNumber = :contractNumber or coalesce(:contractNumber, '#') = '#') ")
    Page<Contract> search(@Param("companyId") Long companyId,
                          @Param("search") String search,
                          @Param("state") String state,
                          @Param("biddingPackageIds") List<String> biddingPackageIds,
                          @Param("vendorIds") List<String> vendorIds,
                          @Param("contractNumber") String contractNumber,
                          Pageable pageable);


    List<Contract> findAllByCompanyId(Long cid);

    Optional<Contract> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer activeStatus, long processInstanceId);
}
