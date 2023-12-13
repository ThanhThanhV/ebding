package com.xdp.service;

import com.xdp.command.BoRequestReportCreateUpdateCommand;
import com.xdp.dto.BiddingPackageDto;
import com.xdp.dto.BoRequestReportCreateUpdateDto;
import com.xdp.dto.BoRequestReportDto;
import com.xdp.dto.BoRequestReportVendorDto;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.event.BoRequestReportCreateUpdateEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BidOpenRequestReport;
import com.xdp.model.BiddingPackageLetter;
import com.xdp.model.BoRequestReportDecision;
import com.xdp.repository.BiddingPackageLetterRepository;
import com.xdp.repository.BoRequestReportRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.BoRequestReportStateEnum;
import com.xdp.utils.enums.BpLetterStateEnum;
import com.xdp.utils.enums.EOStateEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BoRequestReportService implements Loggable {
    private final BoRequestReportRepository boRequestReportRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BiddingPackageService biddingPackageService;
    private final StateService stateService;
    private final BoRequestReportVendorService boRequestReportVendorService;
    private final BoRequestReportDecisionService boRequestReportDecisionService;
    private final BiddingPackageLetterRepository biddingPackageLetterRepository;

    //@Transactional(readOnly = true)
    public BoRequestReportDto findOne(Long companyId,  String id){
        Optional<BidOpenRequestReport> bidOpenRequestReportOptional = boRequestReportRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if(bidOpenRequestReportOptional.isEmpty()){
            throw new BusinessException("bo_request_report_not_found");
        }
        BoRequestReportDto dto = MapperUtils.map(bidOpenRequestReportOptional.get(), BoRequestReportDto.class);
        List<BoRequestReportVendorDto> vendorDtos = boRequestReportVendorService.filterByBoRequestReport(companyId, id);
        List<BoRequestReportDecision> decisions = boRequestReportDecisionService.filterByBidOpenRequestReport(companyId, id);
        List<BiddingPackageLetter> extensionLetters =
                biddingPackageLetterRepository.findByCompanyIdAndBiddingPackageCodeAndStateAndTypeAndStatusOrderByCreateDateAsc
                (companyId, dto.getBiddingPackageCode(), BpLetterStateEnum.APPROVED.getValue(),
                        Constants.EXTENSION_LETTER, Constants.ENTITY_ACTIVE);
        dto.setDecisions(decisions);
        dto.setVendors(vendorDtos);
        dto.setExtensionLetters(extensionLetters);
        return dto;
    }

    @Transactional
    public BidOpenRequestReport create(Long companyId, String actorId, BoRequestReportCreateUpdateCommand command){

        if(command.getVendors() == null || command.getVendors().isEmpty()){
            throw new BusinessException("bo_vendor_empty");
        }

        if(command.getDecisions() == null || command.getDecisions().isEmpty()){
            throw new BusinessException("bo_decision_empty");
        }

        BiddingPackageDto biddingPackage = biddingPackageService.findOne(companyId, command.getBiddingPackageCode());
        if(!BiddingPackageEnum.CLOSE_BIDDING.getValue().equals(biddingPackage.getState())){
            throw new BusinessException("bidding_package_invalid_create_bo");
        }

//       if there are extension letter (not approved or canceled) then do not create bid open request report
        List<BiddingPackageLetter> biddingPackageLetters = biddingPackageLetterRepository.filterExtensionLetter
                (companyId, command.getBiddingPackageCode(), com.xdp.utils.constant.Constants.EXTENSION_LETTER);
        List<String> states = List.of(BpLetterStateEnum.CANCELED.getValue(), BpLetterStateEnum.APPROVED.getValue());
        List<BiddingPackageLetter> extensionLetter = biddingPackageLetters.stream().filter(item -> !states.contains(item
                .getState())).collect(Collectors.toList());
        if (extensionLetter.size() > 0) {
            throw new BusinessException("extension_letter_exists");
        }

        boolean isExist = boRequestReportRepository.existsByCompanyIdAndBiddingPackageCodeAndStatusAndStateNot
                (companyId, command.getBiddingPackageCode(), Constants.ENTITY_ACTIVE,
                        BoRequestReportStateEnum.CANCELED.getValue());
        if(isExist){
            throw new BusinessException("bo_request_report_exist");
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
                .state(BoRequestReportStateEnum.NEW.getValue())
                .prNumbers(command.getPrNumbers())
                .portalOnPublishDate(command.getPortalOnPublishDate())
                .biddingDocumentPublish(command.getBiddingDocumentPublish())
                .description(command.getDescription())
                .reason(command.getReason())
                .expertTeamId(command.getExpertTeamId())
                .expertTeamApprovedRefNo(command.getExpertTeamApprovedRefNo())
                .authorLevel(command.getAuthorLevel())
                .noteBaseAndAdditional(command.getNoteBaseAndAdditional())
                .reportNumber(command.getReportNumber())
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
        if(command.getDecisions() == null || command.getDecisions().isEmpty()){
            throw new BusinessException("bo_decision_empty");
        }
        Optional<BidOpenRequestReport> bidOpenRequestReportOptional = boRequestReportRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if(bidOpenRequestReportOptional.isEmpty()){
            throw new BusinessException("bo_request_report_not_found");
        }
        BidOpenRequestReport bidOpenRequestReport = bidOpenRequestReportOptional.get();
        bidOpenRequestReport.setDescription(command.getDescription());
        bidOpenRequestReport.setReason(command.getReason());
        bidOpenRequestReport.setModifiedDate(Date.from(Instant.now()));
        bidOpenRequestReport.setUpdateBy(actorId);
        bidOpenRequestReport.setExpertTeamId(command.getExpertTeamId());
        bidOpenRequestReport.setExpertTeamApprovedRefNo(command.getExpertTeamApprovedRefNo());
        bidOpenRequestReport.setAuthorLevel(command.getAuthorLevel());
        bidOpenRequestReport.setNoteBaseAndAdditional((command.getNoteBaseAndAdditional()));
        bidOpenRequestReport.setReportNumber(command.getReportNumber());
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
            throw new BusinessException("bo_request_report_not_found");
        }
        BidOpenRequestReport bidOpenRequestReport = bidOpenRequestReportOptional.get();
        boolean isExistNextState = stateService.checkNextState
                (com.xdp.utils.constant.Constants.BID_OPEN_REQUEST_REPORT,
                        com.xdp.utils.constant.Constants.BID_OPEN_REQUEST_REPORT, nextState, bidOpenRequestReport.getState());
        if(!isExistNextState){
            throw new BusinessException("bo_request_report_state_invalid");
        }

        bidOpenRequestReport.setState(nextState);
        bidOpenRequestReport.setUpdateBy(actorId);
        bidOpenRequestReport.setModifiedDate(Date.from(Instant.now()));
        if(BoRequestReportStateEnum.APPROVED.getValue().equals(nextState)){
            biddingPackageService.changeState(companyId, actorId, bidOpenRequestReport.getBiddingPackageCode(),
                    BiddingPackageEnum.REQUEST_OPEN_BIDDING.getValue(), null);
        }

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", BidOpenRequestReport.class.getSimpleName());
            put("refId", id);
            put("state", bidOpenRequestReport.getState());
            put("executedPerson", bidOpenRequestReport.getCreateBy());
            put("executedAt", new Timestamp((new Date()).getTime()));
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return boRequestReportRepository.save(bidOpenRequestReport);
    }

    public void handleEOffice(Long companyId, String id, EOStateEnum state, String reason) {
        BidOpenRequestReport bidOpenRequestReport = boRequestReportRepository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = BoRequestReportStateEnum.APPROVED.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = BoRequestReportStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = BoRequestReportStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = BoRequestReportStateEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = BoRequestReportStateEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = BoRequestReportStateEnum.RECALL.getValue();

        } else {
            // nexState = null;
        }
        if (nexState != null) {
            changeState(companyId, null, bidOpenRequestReport.getId(), nexState);

        }
    }
}

