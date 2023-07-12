package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SingleContractItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface SingleContractItemRepository extends JpaRepository<SingleContractItem, String>, BaseRepo<SingleContractItem, String> {
    List<SingleContractItem> findByCompanyIdAndSingleContractIdAndStatusOrderByPartCode(Long companyId, String singleContractId, Integer status);
}