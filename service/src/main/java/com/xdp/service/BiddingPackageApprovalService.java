package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.command.BpApprovalCreateUpdateCommand;
import com.xdp.dto.BpApprovalDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageApproval;
import com.xdp.model.BpApprovalPropose;
import com.xdp.model.BpApprovalVendor;
import com.xdp.repository.BiddingPackageApprovalRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.BpApprovalStateEnum;
import com.xdp.utils.enums.BpApprovalTypeEnum;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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

    @Transactional(readOnly = true)
    public BpApprovalDto findOne(Long companyId, String actorId, String id) {
        Optional<BiddingPackageApproval> biddingPackageApproval = approvalRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (biddingPackageApproval.isEmpty()) {
            throw new BusinessException("bidding_package_approval_not_found");
        }
        BpApprovalDto dto = MapperUtils.map(biddingPackageApproval, BpApprovalDto.class);
        List<BpApprovalVendor> vendors = bpApprovalVendorService.findByBpApproval(companyId, id);
        List<BpApprovalPropose> proposes = bpApprovalProposeService.findByBpApproval(companyId, id);
        if (vendors != null && vendors.size() > 0){
            dto.setVendors(vendors);
        }
        if (proposes != null && proposes.size() > 0){
            dto.setProposes(proposes);
        }
        return dto;
    }

    @Transactional(readOnly = true)
    public List<BpApprovalDto> findByBiddingPackage(Long companyId, String actorId, String biddingPackageCode, String type) {
        if(StringUtils.isEmpty(type)){
            type = null;
        }
        List<BiddingPackageApproval> biddingPackageApprovals = approvalRepository.filter
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE, null, type);
        if (biddingPackageApprovals.isEmpty()) {
            throw new BusinessException("bidding_package_approval_not_found");
        }
        List<BpApprovalDto> dto = MapperUtils.map(biddingPackageApprovals, BpApprovalDto.class);
        return dto;
    }
}
