package com.xdp.repository;

import com.xdp.model.SingleContractDecision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SingleContractDecisionRepository extends JpaRepository<SingleContractDecision, Long> {
    List<SingleContractDecision> findByCompanyIdAndSingleContractId(Long cid, Long singleContractId);
}
