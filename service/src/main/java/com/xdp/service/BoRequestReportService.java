package com.xdp.service;

import com.xdp.command.BoRequestReportCreateUpdateCommand;
import com.xdp.dto.BiddingPackageDto;
import com.xdp.dto.BoRequestReportCreateUpdateDto;
import com.xdp.event.BoRequestReportCreateUpdateEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.BidOpenRequestReport;
import com.xdp.repository.BoRequestReportRepository;
import com.xdp.utils.enums.BiddingPackageEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BoRequestReportService implements Loggable {
    private final BoRequestReportRepository boRequestReportRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BiddingPackageService biddingPackageService;

    @Transactional(readOnly = true)
    public BidOpenRequestReport findOne(Long companyId,  String id){
        Optional<BidOpenRequestReport> bidOpenRequestReportOptional = boRequestReportRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if(bidOpenRequestReportOptional.isEmpty()){
            throw new BusinessException("bo_request_open_not_found");
        }
        return bidOpenRequestReportOptional.get();
    }

    @Transactional
    public BidOpenRequestReport create(Long companyId, String actorId, BoRequestReportCreateUpdateCommand command){
        BiddingPackageDto biddingPackage = biddingPackageService.findOne(companyId, command.getBiddingPackageCode());
        if(!BiddingPackageEnum.CLOSE_BIDDING.getValue().equals(biddingPackage.getState())){
            throw new BusinessException("bidding_package_invalid_create_bo");
        }

        boolean isExist = boRequestReportRepository.existsByCompanyIdAndBiddingPackageCodeAndStatusAndStateNot
                (companyId, command.getBiddingPackageCode(), Constants.ENTITY_ACTIVE, "CANCELED");
        if(isExist){
            throw new BusinessException("bo_request_open_exist");
        }
        BidOpenRequestReport bidOpenRequestReport = BidOpenRequestReport.builder()
                .companyId(companyId)
                .biddingPackageCode(command.getBiddingPackageCode())
                .biddingPackageName(command.getBiddingPackageName())
                .closeTime(command.getCloseTime())
                .openTime(command.getOpenTime())
                .newCloseTime(command.getNewCloseTime())
                .newOpenTime(command.getNewOpenTime())
                .biddingType(command.getBiddingType())
                .extensionNumber(command.getExtensionNumber())
                .divisionRefNos(command.getDivisionRefNos())
                .state("NEW")
                .prNumbers(command.getPrNumbers())
                .portalOnPublishDate(command.getPortalOnPublishDate())
                .biddingDocumentPublish(command.getBiddingDocumentPublish())
                .description(command.getDescription())
                .reason(command.getReason())
                .expertTeamId(command.getExpertTeamId())
                .expertTeamApprovedRefNo(command.getExpertTeamApprovedRefNo())
                .createBy(actorId)
                .build();
        BidOpenRequestReport savedBoRequestReport = boRequestReportRepository.save(bidOpenRequestReport);

//      save info of decision, vendor
        BoRequestReportCreateUpdateDto data = BoRequestReportCreateUpdateDto.builder()
                .actorId(actorId)
                .action(Constants.CMD_CREATE)
                .bidOpenRequestReportId(savedBoRequestReport.getId())
                .decisionCommands(command.getDecisions())
                .vendorCommands(command.getVendors())
                .build();

        applicationEventPublisher.publishEvent(new BoRequestReportCreateUpdateEvent(companyId, data));

        return savedBoRequestReport;
    }

    @Transactional
    public BidOpenRequestReport update(Long companyId, String actorId, String id, BoRequestReportCreateUpdateCommand command){
        Optional<BidOpenRequestReport> bidOpenRequestReportOptional = boRequestReportRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if(bidOpenRequestReportOptional.isEmpty()){
            throw new BusinessException("bo_request_open_not_found");
        }
        BidOpenRequestReport bidOpenRequestReport = bidOpenRequestReportOptional.get();
        bidOpenRequestReport.setDescription(command.getDescription());
        bidOpenRequestReport.setReason(command.getReason());
        bidOpenRequestReport.setModifiedDate(Date.from(Instant.now()));
        bidOpenRequestReport.setUpdateBy(actorId);
        BidOpenRequestReport savedBoRequestOpen = boRequestReportRepository.save(bidOpenRequestReport);

//        save update info of decision
        BoRequestReportCreateUpdateDto data = BoRequestReportCreateUpdateDto.builder()
                .actorId(actorId)
                .action(Constants.CMD_UPDATE)
                .bidOpenRequestReportId(savedBoRequestOpen.getId())
                .decisionCommands(command.getDecisions())
                .vendorCommands(command.getVendors())
                .build();

        applicationEventPublisher.publishEvent(new BoRequestReportCreateUpdateEvent(companyId, data));
        return savedBoRequestOpen;
    }

    @Transactional
    public BidOpenRequestReport changeState(Long companyId, String actorId, String id, String nextState){
        Optional<BidOpenRequestReport> bidOpenRequestReportOptional = boRequestReportRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if(bidOpenRequestReportOptional.isEmpty()){
            throw new BusinessException("bo_request_open_not_found");
        }
        BidOpenRequestReport bidOpenRequestReport = bidOpenRequestReportOptional.get();
        bidOpenRequestReport.setState(nextState);
        bidOpenRequestReport.setUpdateBy(actorId);
        bidOpenRequestReport.setModifiedDate(Date.from(Instant.now()));
        return boRequestReportRepository.save(bidOpenRequestReport);
    }
}

