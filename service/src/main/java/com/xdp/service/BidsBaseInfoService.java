package com.xdp.service;

import com.xdp.command.BidsOpenReportCreateUpdateCommand;
import com.xdp.dto.BidsBaseInfoDto;
import com.xdp.lib.utils.*;
import com.xdp.model.BidsBaseInfo;
import com.xdp.repository.BidsBaseInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BidsBaseInfoService implements Loggable {
    private final BidsBaseInfoRepository bidsBaseInfoRepository;

    //@Transactional(readOnly = true)
    public List<BidsBaseInfoDto> filterByBidsOpenReport(Long companyId, String bidsOpenReportId, Boolean hasQuotation){
        List<BidsBaseInfo> bidsBaseInfos = bidsBaseInfoRepository.findAllByCompanyIdAndBidsOpenReportIdAndStatus
                (companyId, bidsOpenReportId, Constants.ENTITY_ACTIVE);
        if(hasQuotation != null && hasQuotation){
            bidsBaseInfos =  bidsBaseInfos.stream().filter(o -> o.getActualAmount() != null).collect(Collectors.toList());
        }
        return MapperUtils.map(bidsBaseInfos, BidsBaseInfoDto.class);
    }

    @Transactional
    public List<BidsBaseInfo> createOrUpdate(Long companyId, String actorId, String bidsOpenReportId,
                                             List<BidsOpenReportCreateUpdateCommand.BidsBaseInfoCreateUpdateCommand> commands) {
//        remove all bids base info
        removeAll(companyId, bidsOpenReportId);

//       create or update
        return create(companyId, actorId, bidsOpenReportId, commands);
    }

    private List<BidsBaseInfo> create(Long companyId, String actorId, String bidsOpenReportId,
                                      List<BidsOpenReportCreateUpdateCommand.BidsBaseInfoCreateUpdateCommand> commands){
//        TODO set value of fields by type of bids open report
        List<BidsBaseInfo> bidsBaseInfos = new ArrayList<>();
        for(BidsOpenReportCreateUpdateCommand.BidsBaseInfoCreateUpdateCommand item : commands){
            BidsBaseInfo bidsBaseInfo = BidsBaseInfo.builder()
                    .companyId(companyId)
                    .bidsOpenReportId(bidsOpenReportId)
                    .vendorCode(item.getVendorCode())
                    .formalName(item.getFormalName())
                    .shortName(item.getShortName())
                    .bidsOriginCopyNumber(item.getBidsOriginCopyNumber())
                    .effectiveBids(item.getEffectiveBids())
                    .bidGuarantee(item.getBidGuarantee())
                    .durationOfContract(item.getDurationOfContract())
                    .bidAmount(item.getBidAmount())
                    .discountAmount(item.getDiscountAmount())
                    .actualAmount(item.getActualAmount())
                    .remark(item.getRemark())
                    .requestWithdrawalBids(item.getRequestWithdrawalBids())
                    .sealingStatusBids(item.getSealingStatusBids())
                    .originalInfo(item.getOriginalInfo())
                    .copyNumber(item.getCopyNumber())
                    .validityPeriodProposal(item.getValidityPeriodProposal())
                    .tenderGuaranteeInfo(item.getTenderGuaranteeInfo())
                    .contractExecutionTime(item.getContractExecutionTime())
                    .sealStatusFp(item.getSealStatusFp())
                    .qualifiedTechnicalScore(item.getQualifiedTechnicalScore())
                    .bidFormUnderFp(item.getBidFormUnderFp())
                    .extensionLetter(item.getExtensionLetter())
                    .partCode(item.getPartCode())
                    .createBy(actorId)
                    .note(item.getNote())
                    .build();
            bidsBaseInfos.add(bidsBaseInfo);
        }
        return bidsBaseInfoRepository.saveAll(bidsBaseInfos);
    }

    private void removeAll(Long companyId, String bidsOpenReportId){
        List<BidsBaseInfo> bidsBaseInfo = bidsBaseInfoRepository
                .findAllByCompanyIdAndBidsOpenReportIdAndStatus(companyId, bidsOpenReportId, Constants.ENTITY_ACTIVE);
        if(bidsBaseInfo.size() > 0){
            bidsBaseInfoRepository.deleteAll(bidsBaseInfo);
        }
    }
}
