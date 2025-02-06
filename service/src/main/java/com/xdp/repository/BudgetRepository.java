package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Budget;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BudgetRepository extends BaseRepo<Budget, Long> {
    @Query("SELECT b FROM Budget b WHERE " +
            "(b.budgetCode, b.vendorCode, b.transactionTime, b.currentcyCode, b.versionCode) IN :keys")
    List<Budget> findAllByKeys(@Param("keys") List<Object[]> keys);

    List<Budget> findAllByCompanyId(Long cid);

    List<Budget> findAllByCompanyIdAndTransactionTimeContainingAndVendorCode(Long cid, String time, String vendorCode);
}
