package com.xdp.service;

import com.xdp.model.Budget;
import com.xdp.repository.BudgetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;

    public List<Budget> getAll(Long cid, String uid){
        return budgetRepository.findAllByCompanyId(cid);
    }





}
