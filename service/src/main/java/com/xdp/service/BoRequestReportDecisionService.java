package com.xdp.service;

import com.xdp.command.BoRequestReportCreateUpdateCommand;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BoRequestReportDecision;
import com.xdp.repository.BoRequestReportDecisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BoRequestReportDecisionService implements Loggable {
    private final BoRequestReportDecisionRepository boRequestReportDecisionRepository;

    @Transactional(readOnly = true)
    public List<BoRequestReportDecision> filterByBidOpenRequestReport(Long companyId, String bidOpenRequestReportId){
        List<BoRequestReportDecision> boRequestReportDecisions =
                boRequestReportDecisionRepository.findAllByCompanyIdAndBiddingOpenRequestIdAndStatus
                        (companyId, bidOpenRequestReportId, Constants.ENTITY_ACTIVE);
        return boRequestReportDecisions;
    }

    @Transactional
    public void createOrUpdate(Long companyId, String actorId, String bidOpenRequestReportId,
                               List<BoRequestReportCreateUpdateCommand.BoRequestReportDecisionCommand> commands){
//        remove all decision
        removeAll(companyId, bidOpenRequestReportId);

        List<BoRequestReportDecision> boRequestReportDecisions = new ArrayList<>();
        Date now = Date.from(Instant.now());
        for(BoRequestReportCreateUpdateCommand.BoRequestReportDecisionCommand item : commands){
            BoRequestReportDecision boRequestReportDecision = BoRequestReportDecision.builder()
                    .companyId(companyId)
                    .biddingOpenRequestId(bidOpenRequestReportId)
                    .decisionId(item.getDecisionId())
                    .type(item.getType())
                    .noteBaseAndAdditional(item.getNoteBaseAndAdditional())
                    .createBy(actorId)
                    .updateBy(actorId)
                    .createDate(now)
                    .modifiedDate(now)
                    .build();
            boRequestReportDecisions.add(boRequestReportDecision);
        }
        boRequestReportDecisionRepository.saveAll(boRequestReportDecisions);
    }

    private void removeAll(Long companyId, String bidOpenRequestReportId){
        List<BoRequestReportDecision> boRequestReportVendorList =
                boRequestReportDecisionRepository.findAllByCompanyIdAndBiddingOpenRequestIdAndStatus
                        (companyId, bidOpenRequestReportId, Constants.ENTITY_ACTIVE);
        boRequestReportDecisionRepository.deleteAll(boRequestReportVendorList);
    }
}
