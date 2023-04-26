package com.xdp.service;

import com.xdp.command.BpApprovalCreateUpdateCommand;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BiddingPackageApproval;
import com.xdp.repository.BiddingPackageApprovalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BiddingPackageApprovalService implements Loggable {
    private final BiddingPackageApprovalRepository approvalRepository;
    private final BpApprovalProposeService bpApprovalProposeService;
    private final BpApprovalVendorService bpApprovalVendorService;

    @Transactional
    public BiddingPackageApproval create(Long companyId, String actorId, BpApprovalCreateUpdateCommand command){
        BiddingPackageApproval biddingPackageApproval = BiddingPackageApproval
                .builder()
                .biddingPackageCode(command.getBiddingPackageCode())
                .biddingPackageName(command.getBiddingPackageName())
                .totalAmount(command.getTotalAmount())
                .vendorSelectionMethod(command.getVendorSelectionMethod())
                .biddingType(command.getBiddingType())
                .fundResource(command.getFundResource())
                .partialEstimateAmount(command.getPartialEstimateAmount())
                .title(command.getTitle())
                .legalBase(command.getLegalBase())
                .additionalGrounds(command.getAdditionalGrounds())
                .state("NEW")
                .evaluationTime(command.getEvaluationTime())
                .type("")
                .build();
        BiddingPackageApproval savedApproval = approvalRepository.save(biddingPackageApproval);
        String id = savedApproval.getId();
        if("LCNT".equalsIgnoreCase(command.getType())){
            bpApprovalProposeService.createOrUpdate(companyId, actorId, id, command.getProposes());
        }
        bpApprovalVendorService.createOrUpdate(companyId, actorId, id, command.getVendors());
        return savedApproval;
    }
}
