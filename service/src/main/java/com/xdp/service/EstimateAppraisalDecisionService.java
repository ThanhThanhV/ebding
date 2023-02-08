package com.xdp.service;

import com.xdp.repository.EstimateAppraisalDecisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EstimateAppraisalDecisionService {
    private final EstimateAppraisalDecisionRepository estimateAppraisalDecisionRepository;

    @Transactional
    public void create(Long companyId, String actorId){
//        remove all decisions by estimate appraisal id
//        add new list decisions
    }
}
