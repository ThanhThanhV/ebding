package com.xdp.service;

import com.xdp.dto.EaDecisionDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EstimateAppraisalDecision;
import com.xdp.repository.EstimateAppraisalDecisionRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EstimateAppraisalDecisionService {
    private final EstimateAppraisalDecisionRepository estimateAppraisalDecisionRepository;

    @Transactional
    public void create(Long companyId, String actorId){
//        remove all decisions by estimate appraisal id
//        add new list decisions
    }

    @Transactional(readOnly = true)
    public List<EaDecisionDto> filterByEstimateAppraisal(Long companyId, String estimateAppraisalId){
        List<EstimateAppraisalDecision> estimateAppraisalDecisions = estimateAppraisalDecisionRepository.findAllByCompanyIdAndEstimateAppraisalIdAndStatus
                (companyId, estimateAppraisalId, Constants.ENTITY_ACTIVE);
        return MapperUtils.map(estimateAppraisalDecisions, EaDecisionDto.class);
    }
}
