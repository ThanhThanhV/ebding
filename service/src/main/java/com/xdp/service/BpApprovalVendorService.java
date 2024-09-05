package com.xdp.service;

import com.xdp.command.BpApprovalVendorCommand;
import com.xdp.command.HsStateCommand;
import com.xdp.dto.HandleSituationVendorDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.CompareUtil;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.BpApprovalVendor;
import com.xdp.model.HandleSituationVendor;
import com.xdp.repository.BpApprovalVendorRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.BpApprovalStateEnum;
import com.xdp.utils.enums.BpApprovalVendorStateEnum;
import com.xdp.utils.enums.HsStateEnum;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BpApprovalVendorService  {
    private static final Logger LOGGER = LoggerFactory.getLogger(BpApprovalVendorService.class);
    private final BpApprovalVendorRepository bpApprovalVendorRepository;

    @Transactional
    public void createOrUpdate(Long companyId, String actorId, String biddingPackageApprovalId,
                               List<BpApprovalVendorCommand> command, String action) {
        if (command == null || command.isEmpty()) {
            LOGGER.info("vendor in bidding package approval submission is empty");
            return;
        }
        if (Constants.CMD_CREATE.equals(action)) {
            create(companyId, actorId, biddingPackageApprovalId, command);
        } else {
            update(companyId, actorId, biddingPackageApprovalId, command);
        }
    }

    //@Transactional(readOnly = true)
    public List<BpApprovalVendor> findByBpApproval(Long companyId, String biddingPackageApprovalId) {
        return bpApprovalVendorRepository.findByCompanyIdAndBiddingPackageApprovalIdAndStatus
                (companyId, biddingPackageApprovalId, Constants.ENTITY_ACTIVE);
    }

    private void update(Long companyId, String actorId, String biddingPackageApprovalId,
                        List<BpApprovalVendorCommand> commands) {
//        TODO set value of field by type
        List<BpApprovalVendor> vendors = bpApprovalVendorRepository.findByCompanyIdAndBiddingPackageApprovalIdAndStatus
                (companyId, biddingPackageApprovalId, Constants.ENTITY_ACTIVE);
        Date now = Date.from(Instant.now());
        for (BpApprovalVendor item : vendors) {
            for (BpApprovalVendorCommand vendorCommand : commands) {
                if(CompareUtil.compare(item.getVendorCode(), vendorCommand.getVendorCode())
                        && CompareUtil.compare(item.getPartCode(), vendorCommand.getPartCode())){
                    item.setRank(item.getRank());
                    item.setNegotiatingStatus(item.getNegotiatingStatus());
                    item.setApproveStatus(item.getApproveStatus());
                    item.setWorkContent(item.getWorkContent());
                    item.setExecutionTime(item.getExecutionTime());
                    item.setEvaluationResult(item.getEvaluationResult());
                    item.setTechEvaluationStatus(item.getTechEvaluationStatus());
                    item.setModifiedDate(now);
                    item.setUpdateBy(actorId);
                }
            }
        }
        bpApprovalVendorRepository.saveAll(vendors);
    }

    private void create(Long companyId, String actorId, String biddingPackageApprovalId,
                        List<BpApprovalVendorCommand> command) {
        //        TODO set value of field by type
        Date now = Date.from(Instant.now());
        List<BpApprovalVendor> result = new ArrayList<>();
        for (BpApprovalVendorCommand item : command) {
            BpApprovalVendor vendor = BpApprovalVendor.builder()
                    .companyId(companyId)
                    .biddingPackageApprovalId(biddingPackageApprovalId)
                    .vendorCode(item.getVendorCode())
                    .vendorName(item.getVendorName())
                    .rank(item.getRank())
                    .partCode(item.getPartCode())
                    .biddingPackageApprovalId(biddingPackageApprovalId)
                    .negotiatingStatus(item.getNegotiatingStatus())
                    .approveStatus(item.getApproveStatus())
                    .workContent(item.getWorkContent())
                    .executionTime(item.getExecutionTime())
                    .evaluationResult(item.getEvaluationResult())
                    .techEvaluationStatus(item.getTechEvaluationStatus())
                    .negotiationPass(item.getNegotiationPass())
                    .quotationPrice(item.getQuotationPrice())
                    .createDate(now)
                    .createBy(actorId)
                    .build();
            result.add(vendor);
        }
        bpApprovalVendorRepository.saveAll(result);
    }

    public BpApprovalVendor updateSendState(Long companyId, String uid, String id, String state){
        BpApprovalVendor bpApprovalVendor = bpApprovalVendorRepository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        if (bpApprovalVendor.getState() == null) {
            bpApprovalVendor.setState(state);
            bpApprovalVendorRepository.save(bpApprovalVendor);

            if (state.equals(BpApprovalVendorStateEnum.SENT.getValue())) {
                HsStateCommand nextState = HsStateCommand.builder().nextState(BpApprovalStateEnum.SENT.getValue()).build();
                StaticContextAccessor.getBean(BiddingPackageApprovalService.class).changeState(companyId, uid,
                        bpApprovalVendor.getBiddingPackageApprovalId(), nextState);
            }
        }
        return bpApprovalVendor;
    }
}
