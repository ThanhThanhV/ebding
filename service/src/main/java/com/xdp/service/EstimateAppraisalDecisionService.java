package com.xdp.service;

import com.xdp.command.EaCreateUpdateCommand;
import com.xdp.dto.EaDecisionDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EstimateAppraisalDecision;
import com.xdp.repository.EstimateAppraisalDecisionRepository;
import com.xdp.utils.DateFormatter;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EstimateAppraisalDecisionService implements Loggable {
    private final EstimateAppraisalDecisionRepository estimateAppraisalDecisionRepository;

    @Transactional
    public void create(Long companyId, String actorId, String estimateAppraisalId,
                       List<EaCreateUpdateCommand.EaDecisionCreateCommand> commands){
        removeAllDecision(companyId, estimateAppraisalId);

        process(companyId, actorId, estimateAppraisalId, commands);
    }

    @Transactional(readOnly = true)
    public List<EaDecisionDto> filterByEstimateAppraisal(Long companyId, String estimateAppraisalId){
        List<EstimateAppraisalDecision> estimateAppraisalDecisions =
                estimateAppraisalDecisionRepository.findAllByCompanyIdAndEstimateAppraisalIdAndStatus
                (companyId, estimateAppraisalId, Constants.ENTITY_ACTIVE);
        return MapperUtils.map(estimateAppraisalDecisions, EaDecisionDto.class);
    }


    private void removeAllDecision(Long companyId, String estimateAppraisalId){
        List<EstimateAppraisalDecision> estimateAppraisalDecisions =
                estimateAppraisalDecisionRepository.findAllByCompanyIdAndEstimateAppraisalIdAndStatus
                        (companyId, estimateAppraisalId, Constants.ENTITY_ACTIVE);
        estimateAppraisalDecisionRepository.deleteAll(estimateAppraisalDecisions);
    }

    private void process(Long companyId, String actor, String estimateAppraisalId,
                         List<EaCreateUpdateCommand.EaDecisionCreateCommand> commands){
        List<EstimateAppraisalDecision> decisions = commands.stream().map(item -> {
            Date effectDate, releaseDate;
            try{
                effectDate = DateFormatter.formatDate(item.getEffectDate());
                releaseDate = DateFormatter.formatDate(item.getReleaseDate());
            }catch (ParseException parseException){
                throw new BusinessException("date_format_invalid");
            }
            EstimateAppraisalDecision decision = EstimateAppraisalDecision.builder()
                    .companyId(companyId)
                    .number(item.getNumber())
                    .effectDate(effectDate)
                    .releaseDate(releaseDate)
                    .description(item.getDescription())
                    .releaseOffice(item.getReleaseOffice())
                    .decisionId(item.getDecisionId())
                    .estimateAppraisalId(estimateAppraisalId)
                    .createBy(actor)
                    .build();
            return decision;
        }).collect(Collectors.toList());
        estimateAppraisalDecisionRepository.saveAll(decisions);
    }
}
