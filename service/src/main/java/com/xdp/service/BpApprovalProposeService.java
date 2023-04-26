package com.xdp.service;

import com.xdp.command.BpApprovalCreateUpdateCommand;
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
                               List<BpApprovalCreateUpdateCommand.BpApprovalProposeCommand> command) {
        if (command == null || command.isEmpty()) {
            return;
        }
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
                    .createDate(now)
                    .build();
            result.add(propose);
        }
        bpApprovalProposeRepository.saveAll(result);
    }

    @Transactional(readOnly = true)
    public List<BpApprovalPropose> findByBpApproval(Long companyId, String bpApprovalId){
        return bpApprovalProposeRepository.findByCompanyIdAndBiddingPackageApprovalIdAndStatus
                (companyId, bpApprovalId, Constants.ENTITY_ACTIVE);
    }
}
