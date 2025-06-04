package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ContractItem;
import com.xdp.model.ContractPaymentItem;

import java.util.List;

public interface ContractItemRepo extends BaseRepo<ContractItem, Long> {
    List<ContractItem> findAllByContractIdAndCompanyId(Long id, Long cid);

}
