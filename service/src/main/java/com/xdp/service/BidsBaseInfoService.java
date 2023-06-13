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

    @Transactional(readOnly = true)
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
                                             List<BidsOpenReportCreateUpdateCommand.BidsBaseInfoCreateUpdateCommand> commands,
                                             String action){
        if(Constants.CMD_CREATE.equals(action)){
            return create(companyId, actorId, bidsOpenReportId, commands);
        }
        return update(companyId, actorId, bidsOpenReportId, commands);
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
                    .build();
            bidsBaseInfos.add(bidsBaseInfo);
        }
        return bidsBaseInfoRepository.saveAll(bidsBaseInfos);
    }

    private List<BidsBaseInfo> update(Long companyId, String actorId, String bidsOpenReportId,
                                      List<BidsOpenReportCreateUpdateCommand.BidsBaseInfoCreateUpdateCommand> commands){
//        TODO set value of fields by type of bids open report
        List<BidsBaseInfo> bidsBaseInfos = bidsBaseInfoRepository.findAllByCompanyIdAndBidsOpenReportIdAndStatus
                (companyId, bidsOpenReportId, Constants.ENTITY_ACTIVE);
        Date now = Date.from(Instant.now());

        for(BidsBaseInfo infoItem : bidsBaseInfos){
            for(BidsOpenReportCreateUpdateCommand.BidsBaseInfoCreateUpdateCommand item : commands){
                if(CompareUtil.compare(infoItem.getVendorCode(), item.getVendorCode()) &&
                        CompareUtil.compare(infoItem.getPartCode(), item.getPartCode())){
                    infoItem.setBidsOriginCopyNumber(item.getBidsOriginCopyNumber());
                    infoItem.setEffectiveBids(item.getEffectiveBids());
                    infoItem.setBidGuarantee(item.getBidGuarantee());
                    infoItem.setDurationOfContract(item.getDurationOfContract());
                    infoItem.setBidAmount(item.getBidAmount());
                    infoItem.setDiscountAmount(item.getDiscountAmount());
                    infoItem.setActualAmount(item.getActualAmount());
                    infoItem.setRemark(item.getRemark());
                    infoItem.setRequestWithdrawalBids(item.getRequestWithdrawalBids());
                    infoItem.setSealingStatusBids(item.getSealingStatusBids());
                    infoItem.setOriginalInfo(item.getOriginalInfo());
                    infoItem.setCopyNumber(item.getCopyNumber());
                    infoItem.setValidityPeriodProposal(item.getValidityPeriodProposal());
                    infoItem.setTenderGuaranteeInfo(item.getTenderGuaranteeInfo());
                    infoItem.setContractExecutionTime(item.getContractExecutionTime());
                    infoItem.setSealStatusFp(item.getSealStatusFp());
                    infoItem.setQualifiedTechnicalScore(item.getQualifiedTechnicalScore());
                    infoItem.setBidFormUnderFp(item.getBidFormUnderFp());
                    infoItem.setExtensionLetter(item.getExtensionLetter());
                    infoItem.setUpdateBy(actorId);
                    infoItem.setModifiedDate(now);
                }
            }
        }
        return bidsBaseInfoRepository.saveAll(bidsBaseInfos);
    }
}
