package com.xdp.service;

import com.xdp.command.BpApprovalCreateUpdateCommand;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BpApprovalVendor;
import com.xdp.repository.BpApprovalVendorRepository;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BpApprovalVendorService implements Loggable {
    private final BpApprovalVendorRepository bpApprovalVendorRepository;

    @Transactional
    public void createOrUpdate(Long companyId, String actorId, String biddingPackageApprovalId,
                               List<BpApprovalCreateUpdateCommand.BpApprovalVendorCommand> command, String action) {
        if (command == null || command.isEmpty()) {
            getLogger().info("vendor in bidding package approval submission is empty");
            return;
        }
        if (Constants.CMD_CREATE.equals(action)) {
            create(companyId, actorId, biddingPackageApprovalId, command);
        } else {
            update(companyId, actorId, biddingPackageApprovalId, command, action);
        }
    }

    @Transactional(readOnly = true)
    public List<BpApprovalVendor> findByBpApproval(Long companyId, String biddingPackageApprovalId) {
        return bpApprovalVendorRepository.findByCompanyIdAndBiddingPackageApprovalIdAndStatus
                (companyId, biddingPackageApprovalId, Constants.ENTITY_ACTIVE);
    }

    private void update(Long companyId, String actorId, String biddingPackageApprovalId,
                        List<BpApprovalCreateUpdateCommand.BpApprovalVendorCommand> commands, String action) {
//        TODO set value of field by type
        List<BpApprovalVendor> vendors = bpApprovalVendorRepository.findByCompanyIdAndBiddingPackageApprovalIdAndStatus
                (companyId, biddingPackageApprovalId, Constants.ENTITY_ACTIVE);
        Date now = Date.from(Instant.now());
        for (BpApprovalVendor item : vendors) {
            for (BpApprovalCreateUpdateCommand.BpApprovalVendorCommand vendorCommand : commands) {
                if(CompareUtil.compare(item.getVendorCode(), vendorCommand.getVendorCode())
                        && CompareUtil.compare(item.getPartCode(), vendorCommand.getPartCode())){
                    item.setRank(item.getRank());
                    item.setNegotiatingStatus(item.getNegotiatingStatus());
                    item.setApproveStatus(item.getApproveStatus());
                    item.setWorkContent(item.getWorkContent());
                    item.setExecutionTime(item.getExecutionTime());
                    item.setEvaluationResult(item.getEvaluationResult());
                    item.setRemark(item.getRemark());
                    item.setSummary(item.getSummary());
                    item.setTechEvaluationStatus(item.getTechEvaluationStatus());
                    item.setModifiedDate(now);
                    item.setUpdateBy(actorId);
                }
            }
        }
        bpApprovalVendorRepository.saveAll(vendors);
    }

    private void create(Long companyId, String actorId, String biddingPackageApprovalId,
                        List<BpApprovalCreateUpdateCommand.BpApprovalVendorCommand> command) {
        //        TODO set value of field by type
        Date now = Date.from(Instant.now());
        List<BpApprovalVendor> result = new ArrayList<>();
        for (BpApprovalCreateUpdateCommand.BpApprovalVendorCommand item : command) {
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
                    .remark(item.getRemark())
                    .summary(item.getSummary())
                    .techEvaluationStatus(item.getTechEvaluationStatus())
                    .createDate(now)
                    .createBy(actorId)
                    .build();
            result.add(vendor);
        }
        bpApprovalVendorRepository.saveAll(result);
    }
}
