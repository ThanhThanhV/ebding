package com.xdp.service;

import com.xdp.command.BoRequestReportCreateUpdateCommand;
import com.xdp.dto.BiddingPackageDto;
import com.xdp.dto.BoRequestReportCreateUpdateDto;
import com.xdp.dto.BoRequestReportDto;
import com.xdp.dto.BoRequestReportVendorDto;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.event.BoRequestReportCreateUpdateEvent;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.BiddingPackageLetterRepository;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.BoRequestReportRepository;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.BoRequestReportStateEnum;
import com.xdp.utils.enums.BpLetterStateEnum;
import com.xdp.utils.enums.EOStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BoRequestReportService  {
    private final BoRequestReportRepository boRequestReportRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BiddingPackageService biddingPackageService;
    private final StateService stateService;
    private final BoRequestReportVendorService boRequestReportVendorService;
    private final BoRequestReportDecisionService boRequestReportDecisionService;
    private final BiddingPackageLetterRepository biddingPackageLetterRepository;
    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;
    //@Transactional(readOnly = true)
    public BoRequestReportDto findOne(Long companyId,  Long id){
        Optional<BidOpenRequestReport> bidOpenRequestReportOptional = boRequestReportRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if(bidOpenRequestReportOptional.isEmpty()){
            throw new BusinessException("bo_request_report_not_found");
        }
        BoRequestReportDto dto = MapperUtils.map(bidOpenRequestReportOptional.get(), BoRequestReportDto.class);
        List<BoRequestReportVendorDto> vendorDtos = boRequestReportVendorService.filterByBoRequestReport(companyId, id+"");
        List<BoRequestReportDecision> decisions = boRequestReportDecisionService.filterByBidOpenRequestReport(companyId, id+"");
        List<BiddingPackageLetter> extensionLetters =
                biddingPackageLetterRepository.findByCompanyIdAndBiddingPackageCodeAndBplStateAndTypeAndStatusOrderByCreateDateAsc
                (companyId, dto.getBiddingPackageCode(), BpLetterStateEnum.APPROVED.getValue(),
                        Constants.EXTENSION_LETTER, Constants.ENTITY_ACTIVE);
        dto.setDecisions(decisions);
        dto.setVendors(vendorDtos);
        dto.setExtensionLetters(extensionLetters);
        dto.buildConfigWorkflow();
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

        boolean isExist = boRequestReportRepository.existsByCompanyIdAndBiddingPackageCodeAndStatusAndBorrStateNot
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
                .borrState(BoRequestReportStateEnum.NEW.getValue())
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

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                BidOpenRequestReport.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(savedBoRequestReport).getMap());
        workflowService.startRequest(RequestContext.of(companyId, actorId), savedBoRequestReport.getId(), entityName, entityName,  bidOpenRequestReport.getBiddingPackageName(), variables);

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
    public BidOpenRequestReport update(Long companyId, String actorId, Long id, BoRequestReportCreateUpdateCommand command){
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
        bidOpenRequestReport.setModifiedDate(Instant.now());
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
    public BidOpenRequestReport changeState(Long companyId, String actorId, Long id, String nextState){
        Optional<BidOpenRequestReport> bidOpenRequestReportOptional = boRequestReportRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if(bidOpenRequestReportOptional.isEmpty()){
            throw new BusinessException("bo_request_report_not_found");
        }
        BidOpenRequestReport bidOpenRequestReport = bidOpenRequestReportOptional.get();
        boolean isExistNextState = stateService.checkNextState
                (com.xdp.utils.constant.Constants.BID_OPEN_REQUEST_REPORT,
                        com.xdp.utils.constant.Constants.BID_OPEN_REQUEST_REPORT, nextState, bidOpenRequestReport.getBorrState());
        if(!isExistNextState){
            throw new BusinessException("bo_request_report_state_invalid");
        }
        bidOpenRequestReport.setBorrState(nextState);
        bidOpenRequestReport.setState(nextState);
        bidOpenRequestReport.setUpdateBy(actorId);
        bidOpenRequestReport.setModifiedDate(Instant.now());
        if(BoRequestReportStateEnum.APPROVED.getValue().equals(nextState)){
            biddingPackageService.changeState(companyId, actorId, bidOpenRequestReport.getBiddingPackageCode(),
                    BiddingPackageEnum.REQUEST_OPEN_BIDDING.getValue(), null);
        }

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", BidOpenRequestReport.class.getSimpleName());
            put("refId", id);
            put("state", bidOpenRequestReport.getBorrState());
            put("executedPerson", bidOpenRequestReport.getCreateBy());
            put("executedAt", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return boRequestReportRepository.save(bidOpenRequestReport);
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason) {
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

    public void checkLogError(String data , String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    public void syncWaiting( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.PENDING , req); // 2 chờ phê duyệt
    }

    public void syncReject( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.REJECT, req); // từ chối
    }

    public void syncApprove( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.APPROVED , req); // 3 phê duyệt
    }

    public void syncCancel( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.CANCELED , req); // 3 phê duyệt
    }

    private final BiddingPackageRepository biddingPackageRepository;

    public void syncStage(Long cid , String uid , String stage , Map<String , Object> req) {
        if(req.get("processInstanceId") == null){
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = boRequestReportRepository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new BidOpenRequestReport());
        if(pr.isNew()){
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        if(stage.equalsIgnoreCase(Constants.APPROVED)){
            BiddingPackage biddingPackage = biddingPackageRepository.findByCode(pr.getBiddingPackageCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói thầu với code =" + pr.getBiddingPackageCode()));
            biddingPackage.setNewCloseTime(pr.getNewCloseTime());
            biddingPackage.setNewOpenTime(pr.getNewOpenTime());
            biddingPackage.setState(BiddingPackageEnum.REQUEST_OPEN_BIDDING.getValue());
            biddingPackageRepository.save(biddingPackage);
        }


        pr.setState(stage);
        pr.setBorrState(stage);
        boRequestReportRepository.save(pr);
    }
}

