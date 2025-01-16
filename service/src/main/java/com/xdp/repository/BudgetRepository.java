package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Budget;
import org.springframework.stereotype.Repository;

@Repository
public interface BudgetRepository extends BaseRepo<Budget, Long> {

}
