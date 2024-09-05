package com.xdp.service;

import com.xdp.command.VspCreateUpdateCommand;

import com.xdp.model.VendorSelectionPlanDecision;
import com.xdp.repository.VspDecisionRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VspDecisionService  {
    private static final Logger LOGGER = LoggerFactory.getLogger(VspDecisionService.class);
    private final VspDecisionRepository vspDecisionRepository;

    @Transactional
    public void create(Long companyId, String actor, String vendorSelectionPlanId,
                       List<VspCreateUpdateCommand.VspDecisionCreateCommand> commands){
        LOGGER.info("Create vsp decision by vendor selection plan '{}' in company '{}'",
                vendorSelectionPlanId, companyId);
//        remove decisions
        removeByVendorSelectionPlan(companyId, vendorSelectionPlanId);

        Date now = Date.from(Instant.now());
//        filter duplicate decision
        List<String> distinctDecisionId = commands.stream()
                .map(VspCreateUpdateCommand.VspDecisionCreateCommand::getDecision)
                .distinct()
                .collect(Collectors.toList());
        List<VspCreateUpdateCommand.VspDecisionCreateCommand> result = new ArrayList<>();
        for(String item : distinctDecisionId){
            VspCreateUpdateCommand.VspDecisionCreateCommand command = commands.stream()
                    .filter(o -> o.getDecision().equals(item))
                    .findFirst()
                    .get();
            result.add(command);
        }
        List<VendorSelectionPlanDecision> vspDecisions = result.stream().map(item ->
            VendorSelectionPlanDecision.builder()
                    .companyId(companyId)
                    .number(item.getNumber())
                    .description(item.getDescription())
                    .effectDate(item.getEffectDate())
                    .releaseDate(item.getReleaseDate())
                    .releaseOffice(item.getReleaseOffice())
                    .vendorSelectionPlanId(vendorSelectionPlanId)
                    .decision(item.getDecision())
                    .type(item.getType())
                    .createBy(actor)
                    .createDate(now)
                    .build()
        ).collect(Collectors.toList());
        vspDecisionRepository.saveAll(vspDecisions);
    }

    private void removeByVendorSelectionPlan(Long companyId, String vendorSelectionPlanId){
        List<VendorSelectionPlanDecision> decisions = vspDecisionRepository.findByCompanyIdAndVendorSelectionPlanId
                (companyId, vendorSelectionPlanId);
        vspDecisionRepository.deleteAll(decisions);
    }
}
