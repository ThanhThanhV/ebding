package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.command.VspCreateCommand;
import com.xdp.dto.VendorSelectionPlanDetailDto;
import com.xdp.dto.VendorSelectionPlanDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.VendorSelectionPlan;
import com.xdp.model.VendorSelectionPlanDecision;
import com.xdp.repository.VendorSelectionPlanDecisionRepository;
import com.xdp.repository.VendorSelectionPlanRepository;
import com.xdp.utils.DateFormatter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class VendorSelectionPlanService {
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private final VendorSelectionPlanDecisionRepository vendorSelectionPlanDecisionRepository;
    private final VspPartService vspPartService;
    private final VspDecisionService vspDecisionService;

    @Transactional(readOnly = true)
    public Page<VendorSelectionPlanDto> filter(Long companyId, String actor, String query, List<String> state,
                                               List<String> biddingType, List<String> vendorSelectionMethod,
                                               List<String> contractType, String from, String to,Pageable pageable) {

        Date fromDate = null, toDate = null;

        try {
            if (from != null) {
                fromDate = DateFormatter.formatDate(from);
            }
            if (to != null) {
                toDate = DateFormatter.formatDate(to);
            }
        } catch (Exception ex) {
            throw new BsrException(500, ex.getMessage());
        }

        Page<VendorSelectionPlan> page = vendorSelectionPlanRepository.filter
                (companyId, query, state, biddingType, vendorSelectionMethod, contractType, fromDate, toDate, pageable);
        List<VendorSelectionPlanDto> dto = MapperUtils.map(page.getContent(), VendorSelectionPlanDto.class);
        return new PageImpl<>(dto, pageable, page.getTotalElements());
    }

    public VendorSelectionPlanDetailDto detail(Long companyId, String id) {

        Optional<VendorSelectionPlan> vendorSelectionPlanOpt= vendorSelectionPlanRepository.findByCompanyIdAndIdAndStatus(
                companyId, id, Constants.ENTITY_ACTIVE);

        if (vendorSelectionPlanOpt.isEmpty()) {
            throw new BsrException(400, "not-found");
        }

        VendorSelectionPlan vendorSelectionPlan = vendorSelectionPlanOpt.get();

        VendorSelectionPlanDetailDto result = MapperUtils.map(vendorSelectionPlan, VendorSelectionPlanDetailDto.class);

        List<VendorSelectionPlanDecision> decides = vendorSelectionPlanDecisionRepository.findByCompanyIdAndVendorSelectionPlanIdAndStatus(
                companyId, vendorSelectionPlan.getId(), Constants.ENTITY_ACTIVE
        );

        result.setDecisions(Arrays.asList(decides.toArray()));

        return result;
    }

    @Transactional
    public VendorSelectionPlanDto createOrUpdate(Long companyId, String actor, VspCreateCommand vspCreateCommand){
        VendorSelectionPlan vendorSelectionPlan;
        if(StringUtils.isEmpty(vspCreateCommand.getId())){
            vendorSelectionPlan = create(companyId, actor, vspCreateCommand);
        }else{
//            update vendor selection plan
            vendorSelectionPlan = null;
        }
        return vendorSelectionPlan != null ? MapperUtils.map(vendorSelectionPlan, VendorSelectionPlanDto.class) : null;
    }

    private VendorSelectionPlan create(Long companyId, String actor, VspCreateCommand vspCreateCommand) {
        VendorSelectionPlan vsp = build(companyId, actor, vspCreateCommand);
        VendorSelectionPlan vendorSelectionPlan = vendorSelectionPlanRepository.save(vsp);
//        create part of vendor selection plan
        String id = vendorSelectionPlan.getId();
        vspPartService.create(companyId, actor, id, vspCreateCommand.getBiddingPackageCode(), vspCreateCommand.getParts());
        vspDecisionService.create(companyId,actor, id, vspCreateCommand.getDecisions());
        return vendorSelectionPlan;
    }

    private VendorSelectionPlan build(Long companyId, String actor, VspCreateCommand command) {
        return VendorSelectionPlan.builder()
                .companyId(companyId)
                .biddingPackageCode(command.getBiddingPackageCode())
                .biddingPackageName(command.getBiddingPackageName())
                .biddingType(command.getBiddingType())
                .contractType(command.getContractType())
                .totalAmount(command.getTotalAmount())
                .estimateCost(command.getEstimateCost())
                .vendorSelectionMethod(command.getVendorSelectionMethod())
                .authorizationLevel(command.getAuthorizationLevel())
                .state("NEW")
                .biddingType(command.getBiddingType())
                .fundResource(command.getFundResource())
                .prNumbers(command.getPrNumbers())
                .divisionRefNos(command.getDivisionRefNos())
                .durationOfContract(command.getDurationOfContract())
                .estimateStartTime(command.getEstimateStartTime())
                .publishTimeNo(command.getPublishTimeNo())
                .publishTimeUnit(command.getPublishTimeUnit())
                .partNumber(command.getPartNumber())
                .createBy(actor)
                .build();
    }
}
