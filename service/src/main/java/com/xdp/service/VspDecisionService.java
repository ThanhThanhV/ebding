package com.xdp.service;

import com.xdp.command.VspCreateCommand;
import com.xdp.model.VendorSelectionPlanDecision;
import com.xdp.repository.VspDecisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VspDecisionService {
    private final VspDecisionRepository vspDecisionRepository;

    @Transactional
    public void create(Long companyId, String actor, String vendorSelectionPlanId,
                       List<VspCreateCommand.VspDecisionCreateCommand> commands){
        Date now = Date.from(Instant.now());
        List<VendorSelectionPlanDecision> vspDecisions = commands.stream().map(item ->
            VendorSelectionPlanDecision.builder()
                    .companyId(companyId)
                    .number(item.getNumber())
                    .description(item.getDescription())
                    .effectDate(item.getEffectDate())
                    .releaseDate(item.getReleaseDate())
                    .releaseOffice(item.getReleaseOffice())
                    .vendorSelectionPlanId(vendorSelectionPlanId)
                    .decision(item.getDecision())
                    .createBy(actor)
                    .createDate(now)
                    .build()
        ).collect(Collectors.toList());
        vspDecisionRepository.saveAll(vspDecisions);
    }
}
