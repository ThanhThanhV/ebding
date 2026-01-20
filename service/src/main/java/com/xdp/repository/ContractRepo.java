package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Contract;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ContractRepo extends BaseRepo<Contract, Long>, JpaSpecificationExecutor<Contract> {
    @Query(value = "select ce from Contract ce " +
            "where ce.companyId = :companyId " +
            "order by ce.createDate desc")
    Page<Contract> findAllByCompanyId(@Param("companyId") Long companyId, Pageable pageable);

    List<Contract> findAllById(Iterable<Long> ids);
    List<Contract> findAllByCompanyId(Long cid);

    Optional<Contract> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer activeStatus, long processInstanceId);
}
