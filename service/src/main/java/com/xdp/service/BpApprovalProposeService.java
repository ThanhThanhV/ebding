package com.xdp.service;

import com.xdp.command.BpApprovalCreateUpdateCommand;
import com.xdp.lib.utils.CompareUtil;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BpApprovalPropose;
import com.xdp.repository.BpApprovalProposeRepository;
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
public class BpApprovalProposeService implements Loggable {
    private final BpApprovalProposeRepository bpApprovalProposeRepository;

    @Transactional
    public void createOrUpdate(Long companyId, String actorId, String bpApprovalId,
                               List<BpApprovalCreateUpdateCommand.BpApprovalProposeCommand> command, String action) {
        if (command == null || command.isEmpty()) {
            return;
        }
        if (Constants.CMD_CREATE.equals(action)) {
            create(companyId, actorId, bpApprovalId, command);
        }else{
            update(companyId, actorId, bpApprovalId, command);
        }
    }

    private void create(Long companyId, String actorId, String bpApprovalId,
                        List<BpApprovalCreateUpdateCommand.BpApprovalProposeCommand> command) {
        List<BpApprovalPropose> result = new ArrayList<>();
        Date now = Date.from(Instant.now());
        for (BpApprovalCreateUpdateCommand.BpApprovalProposeCommand item : command) {
            BpApprovalPropose propose = BpApprovalPropose.builder()
                    .companyId(companyId)
                    .createBy(actorId)
                    .biddingPackageApprovalId(bpApprovalId)
                    .partCode(item.getPartCode())
                    .remark(item.getRemark())
                    .financeResource(item.getFinanceResource())
                    .changeEstimate(item.getChangeEstimate())
                    .estimateRemark(item.getEstimateRemark())
                    .warrantyTime(item.getWarrantyTime())
                    .executionTime(item.getExecutionTime())
                    .vendorCode(item.getVendorCode())
                    .vendorName(item.getVendorName())
                    .contractType(item.getContractType())
                    .generalTotalAmount(item.getGeneralTotalAmount())
                    .generalTotalAmountInWord(item.getGeneralTotalAmountInWord())
                    .createDate(now)
                    .build();
            result.add(propose);
        }
        bpApprovalProposeRepository.saveAll(result);
    }

    private void update(Long companyId, String actorId, String bpApprovalId,
                        List<BpApprovalCreateUpdateCommand.BpApprovalProposeCommand> command) {
        List<BpApprovalPropose> bpApprovalProposes = bpApprovalProposeRepository.findByCompanyIdAndBiddingPackageApprovalIdAndStatus
                (companyId, bpApprovalId, Constants.ENTITY_ACTIVE);
        Date now = Date.from(Instant.now());
        for (BpApprovalPropose item : bpApprovalProposes) {
            for (BpApprovalCreateUpdateCommand.BpApprovalProposeCommand proposeCommand : command) {
                if (CompareUtil.compare(item.getPartCode(), proposeCommand.getPartCode())) {
                    item.setRemark(proposeCommand.getRemark());
                    item.setFinanceResource(proposeCommand.getFinanceResource());
                    item.setChangeEstimate(proposeCommand.getChangeEstimate());
                    item.setEstimateRemark(proposeCommand.getEstimateRemark());
                    item.setWarrantyTime(proposeCommand.getWarrantyTime());
                    item.setExecutionTime(proposeCommand.getExecutionTime());
                    item.setUpdateBy(actorId);
                    item.setModifiedDate(now);
                }
            }
        }
        bpApprovalProposeRepository.saveAll(bpApprovalProposes);
    }

    //@Transactional(readOnly = true)
    public List<BpApprovalPropose> findByBpApproval(Long companyId, String bpApprovalId) {
        return bpApprovalProposeRepository.findByCompanyIdAndBiddingPackageApprovalIdAndStatus
                (companyId, bpApprovalId, Constants.ENTITY_ACTIVE);
    }
}
