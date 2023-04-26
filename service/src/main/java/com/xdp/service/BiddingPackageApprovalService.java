package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.command.BpApprovalCreateUpdateCommand;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BiddingPackageApproval;
import com.xdp.repository.BiddingPackageApprovalRepository;
import com.xdp.utils.enums.BpApprovalStateEnum;
import com.xdp.utils.enums.BpApprovalTypeEnum;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BiddingPackageApprovalService implements Loggable {
    private final BiddingPackageApprovalRepository approvalRepository;
    private final BpApprovalProposeService bpApprovalProposeService;
    private final BpApprovalVendorService bpApprovalVendorService;
    private final ObjectMapper objectMapper;

    @Transactional
    public BiddingPackageApproval create(Long companyId, String actorId, BpApprovalCreateUpdateCommand command)
            throws JsonProcessingException {
        String legalBase = null;
        String partialEstimateAmount = null;
        if (command.getLegalBase() != null && command.getLegalBase().size() > 0) {
            legalBase = objectMapper.writeValueAsString(command.getLegalBase());
        }
        if (command.getPartialEstimateAmount() != null && command.getPartialEstimateAmount().size() > 0) {
            partialEstimateAmount = StringUtils.join(command.getPartialEstimateAmount(), ";");
        }

        BiddingPackageApproval biddingPackageApproval = BiddingPackageApproval
                .builder()
                .companyId(companyId)
                .biddingPackageCode(command.getBiddingPackageCode())
                .biddingPackageName(command.getBiddingPackageName())
                .totalAmount(command.getTotalAmount())
                .vendorSelectionMethod(command.getVendorSelectionMethod())
                .biddingType(command.getBiddingType())
                .fundResource(command.getFundResource())
                .partialEstimateAmount(partialEstimateAmount)
                .title(command.getTitle())
                .legalBase(legalBase)
                .additionalGrounds(command.getAdditionalGrounds())
                .state(BpApprovalStateEnum.NEW.getValue())
                .evaluationTime(command.getEvaluationTime())
                .type(command.getType())
                .createBy(actorId)
                .build();
        BiddingPackageApproval savedApproval = approvalRepository.save(biddingPackageApproval);
        String id = savedApproval.getId();
        if (BpApprovalTypeEnum.VENDOR_SELECTION_PLAN_APPROVAL.getValue().equalsIgnoreCase(command.getType())) {
            bpApprovalProposeService.createOrUpdate(companyId, actorId, id, command.getProposes());
        }
        bpApprovalVendorService.createOrUpdate(companyId, actorId, id, command.getVendors());
        return savedApproval;
    }
}
