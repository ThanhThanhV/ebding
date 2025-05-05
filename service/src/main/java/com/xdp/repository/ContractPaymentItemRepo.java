package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ContractPaymentItem;

import java.util.List;

public interface ContractPaymentItemRepo extends BaseRepo<ContractPaymentItem, Long> {
    List<ContractPaymentItem> findAllByContractIdAndCompanyId(Long id, Long cid);

}
