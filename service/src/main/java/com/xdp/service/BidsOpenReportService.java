package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.event.AsyncChangeStateEvent;
import com.xdp.event.AsyncCompleteAndCreateCheckListEvent;
import com.xdp.event.AsyncUpdateCheckListEvent;
import com.xdp.event.BidsOpenReportCreateUpdateEvent;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.*;
import com.xdp.model.*;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.BidsOpenReportRepository;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
public class BidsOpenReportService {
    private static final Logger LOGGER = LoggerFactory.getLogger(BidsOpenReportService.class);
    private final BidsOpenReportRepository bidsOpenReportRepository;
    private final BidsVendorService bidsVendorService;
    private final BidsBaseInfoService bidsBaseInfoService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final StateService stateService;
    private final BiddingPackageService biddingPackageService;
    private final ObjectMapper objectMapper;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final WorkflowService workflowService;

    //@Transactional(readOnly = true)
    public BidsOpenReportDto findOne(Long companyId, String actorId, Long id) {
        Optional<BidsOpenReport> bidsOpenReportOptional = bidsOpenReportRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (bidsOpenReportOptional.isEmpty()) {
            throw new BusinessException("bids_open_report_not_found");
        }
        BidsOpenReportDto dto = MapperUtils.map(bidsOpenReportOptional.get(), BidsOpenReportDto.class);
        List<BidsVendorDto> bidsVendorDtos = bidsVendorService.filterByBidsOpenReport(companyId, id);
        List<BidsBaseInfoDto> bidsBaseInfoDtos = bidsBaseInfoService.filterByBidsOpenReport(companyId, id + "", null);
        dto.setBidsVendors(bidsVendorDtos);
        dto.setBidsBaseInfos(bidsBaseInfoDtos);
        dto.buildConfigWorkflow();
        return dto;
    }

    @Transactional
    public BidsOpenReportDto create(Long companyId, String actorId, BidsOpenReportCreateUpdateCommand command) throws JsonProcessingException {
//        TODO set value of field by type
        boolean isExist = bidsOpenReportRepository.existsByCompanyIdAndBiddingPackageCodeAndTypeAndStatusAndBorStateNot
                (companyId, command.getBiddingPackageCode(), command.getType(), Constants.ENTITY_ACTIVE,
                        BidsOpenReportStateEnum.CANCELED.getValue());
        if (isExist) {
            throw new BusinessException("bids_open_report_of_bidding_package_exist");
        }
        BiddingPackageDto biddingPackage = biddingPackageService.findOne(companyId, command.getBiddingPackageCode());
        String biddingPackageState = biddingPackage.getState();

//        validate condition to create bids open report, technical proposal report, financial proposal report
        if (BidsOpenReportTypeEnum.BIDS_OPEN_REPORT.getValue().equals(command.getType())) {
            if (!BiddingPackageEnum.OPEN_BIDDING.getValue().equals(biddingPackageState)) {
                throw new BusinessException("bidding_package_state_not_invalid");
            }
        } else if (BidsOpenReportTypeEnum.TECHNICAL_PROPOSAL_REPORT.getValue().equals(command.getType())) {
            if (!BiddingPackageEnum.OPEN_TECHNICAL_PROPOSAL.getValue().equals(biddingPackageState)) {
                throw new BusinessException("bidding_package_state_not_invalid");
            }
        } else if (BidsOpenReportTypeEnum.FINANCIAL_PROPOSAL_REPORT.getValue().equals(command.getType())) {
            if (!BiddingPackageEnum.OPEN_FINANCIAL_PROPOSAL.getValue().equals(biddingPackageState)) {
                throw new BusinessException("bidding_package_state_not_invalid");
            }
        }
        String reOfferVendors = null;
        if (BidsOpenReportTypeEnum.PRICE_RE_OFFER_REPORT.getValue().equals(command.getType()) && command.getReOfferVendors() != null
                && command.getReOfferVendors().size() > 0) {
            reOfferVendors = objectMapper.writeValueAsString(command.getReOfferVendors());
        }
        String officeRepresentatives = null;
        if (command.getOfficeRepresentatives() != null && command.getOfficeRepresentatives().size() > 0) {
            officeRepresentatives = objectMapper.writeValueAsString(command.getOfficeRepresentatives());
        }
        if (StringUtils.isEmpty(command.getReOffer())) {
            command.setReOffer("0");
        }
        String vendorSubmissions = null;
        if (command.getVendorSubmissions() != null && command.getVendorSubmissions().size() > 0) {
            vendorSubmissions = objectMapper.writeValueAsString(command.getVendorSubmissions());
        }
        BidsOpenReport bidsOpenReport = BidsOpenReport.builder()
                .companyId(companyId)
                .biddingPackageCode(command.getBiddingPackageCode())
                .biddingPackageName(command.getBiddingPackageName())
                .biddingType(command.getBiddingType())
                .openAddress(command.getOpenAddress())
                .openMethod(command.getOpenMethod())
                .closeTime(command.getCloseTime())
                .openTime(command.getOpenTime())
                .receiveTime(command.getReceiveTime())
                .openCompleteTime(command.getOpenCompleteTime())
                .type(command.getType())
                .state(BidsOpenReportStateEnum.NEW.getValue())
                .currencyCode(command.getCurrencyCode())
                .decisionRefNo(command.getDecisionRefNo())
                .approvedDate(command.getApprovedDate())
                .authorizationLevel(command.getAuthorizationLevel())
                .reOfferVendors(reOfferVendors)
                .officeRepresentatives(officeRepresentatives)
                .reOffer(command.getReOffer())
                .vendorSubmissions(vendorSubmissions)
                .reportNumber(command.getReportNumber())
                .createBy(actorId)
                .borState(BidsOpenReportStateEnum.NEW.getValue())
                .build();

        BidsOpenReport savedBidsOpenReport = bidsOpenReportRepository.save(bidsOpenReport);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                BidsOpenReport.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(savedBidsOpenReport).getMap());
       workflowService.startRequest(RequestContext.of(companyId, actorId), savedBidsOpenReport.getId(), entityName, entityName, bidsOpenReport.getBiddingPackageName(), variables);

        if (BidsOpenReportTypeEnum.BIDS_OPEN_REPORT.getValue().equals(command.getType())) {
            // Check list
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_190.getValue())
                    .refType(BiddingDocument.class.getSimpleName())
                    .refId(bidsOpenReport.getBiddingPackageCode())
                    .state(ObjectAssignStateEnum.COMPLETED.getValue())
                    .userId(biddingPackage.getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();
            CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

            createCheckListDto = CheckListCreateCommand.builder()
                    .biddingPackageCode(bidsOpenReport.getBiddingPackageCode())
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_210.getValue())
                    .refType(BidsOpenReport.class.getSimpleName())
                    .refId(bidsOpenReport.getBiddingPackageCode())
                    .payload(CheckListPayloadDto.builder()
                            .type(BiddingPackage.class.getSimpleName())
                            .code(bidsOpenReport.getBiddingPackageCode())
                            .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, bidsOpenReport.getBiddingPackageCode()))
                            .build()
                    )
                    .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                    .masterUid(biddingPackage.getCreateBy())
                    .title("Tao HSMT/HSYC")
                    .involve(List.of(biddingPackage.getCreateBy()))
                    .build();


            CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                    .completeCommand(completeCheckListDto)
                    .createCommand(createCheckListDto)
                    .build();

            applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
        } else if (BidsOpenReportTypeEnum.TECHNICAL_PROPOSAL_REPORT.getValue().equals(command.getType())) {
            // Check list
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_200.getValue())
                    .refType(BiddingDocument.class.getSimpleName())
                    .refId(bidsOpenReport.getBiddingPackageCode())
                    .state(ObjectAssignStateEnum.COMPLETED.getValue())
                    .userId(biddingPackage.getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();
            CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

            createCheckListDto = CheckListCreateCommand.builder()
                    .biddingPackageCode(bidsOpenReport.getBiddingPackageCode())
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_220.getValue())
                    .refType(BidsOpenReport.class.getSimpleName())
                    .refId(bidsOpenReport.getBiddingPackageCode())
                    .payload(CheckListPayloadDto.builder()
                            .type(BiddingPackage.class.getSimpleName())
                            .code(bidsOpenReport.getBiddingPackageCode())
                            .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, bidsOpenReport.getBiddingPackageCode()))
                            .build()
                    )
                    .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                    .masterUid(biddingPackage.getCreateBy())
                    .title("Tao HSMT/HSYC")
                    .involve(List.of(biddingPackage.getCreateBy()))
                    .build();


            CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                    .completeCommand(completeCheckListDto)
                    .createCommand(createCheckListDto)
                    .build();

            applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
        } else if (BidsOpenReportTypeEnum.FINANCIAL_PROPOSAL_REPORT.getValue().equals(command.getType())) {

            // Check list
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_310.getValue())
                    .refType(BidsOpenReport.class.getSimpleName())
                    .refId(bidsOpenReport.getBiddingPackageCode())
                    .state(ObjectAssignStateEnum.COMPLETED.getValue())
                    .userId(bidsOpenReport.getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();
            CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

            createCheckListDto = CheckListCreateCommand.builder()
                    .biddingPackageCode(bidsOpenReport.getBiddingPackageCode())
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_320.getValue())
                    .refType(BidsOpenReport.class.getSimpleName())
                    .refId(bidsOpenReport.getBiddingPackageCode())
                    .payload(CheckListPayloadDto.builder()
                            .type(BiddingPackage.class.getSimpleName())
                            .code(bidsOpenReport.getBiddingPackageCode())
                            .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, bidsOpenReport.getBiddingPackageCode()))
                            .build()
                    )
                    .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                    .masterUid(bidsOpenReport.getCreateBy())
                    .title("Trình ký Biên bản tiếp nhận và mở HSĐXTC")
                    .involve(List.of(bidsOpenReport.getCreateBy()))
                    .build();


            CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                    .completeCommand(completeCheckListDto)
                    .createCommand(createCheckListDto)
                    .build();

            applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
        }
//        create bids vendor, bids base info
        BidsOpenReportCreateUpdateDto data = BidsOpenReportCreateUpdateDto.builder()
                .bidsOpenReportId(savedBidsOpenReport.getId())
                .actorId(actorId)
                .action(Constants.CMD_CREATE)
                .bidsVendorCreateCommands(command.getBidsVendors())
                .bidsBaseInfoCreateUpdateCommands(command.getBidsBaseInfos())
                .build();
        applicationEventPublisher.publishEvent(new BidsOpenReportCreateUpdateEvent(companyId, data));
        return MapperUtils.map(savedBidsOpenReport, BidsOpenReportDto.class);
    }

    @Transactional
    public BidsOpenReportDto update(Long companyId, String actorId, Long id, BidsOpenReportCreateUpdateCommand command) throws JsonProcessingException {
        //        TODO set value of field by type
        Optional<BidsOpenReport> bidsOpenReportOptional = bidsOpenReportRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (bidsOpenReportOptional.isEmpty()) {
            throw new BusinessException("bids_open_report_not_found");
        }
        BidsOpenReport bidsOpenReport = bidsOpenReportOptional.get();
        bidsOpenReport.setOpenAddress(command.getOpenAddress());
        bidsOpenReport.setOpenMethod(command.getOpenMethod());
        bidsOpenReport.setReceiveTime(command.getReceiveTime());
        bidsOpenReport.setOpenCompleteTime(command.getOpenCompleteTime());
        bidsOpenReport.setCurrencyCode(command.getCurrencyCode());
        bidsOpenReport.setDecisionRefNo(command.getDecisionRefNo());
        bidsOpenReport.setApprovedDate(command.getApprovedDate());
        bidsOpenReport.setAuthorizationLevel(command.getAuthorizationLevel());
        bidsOpenReport.setReportNumber(command.getReportNumber());
        String officeRepresentatives = null;
        if (command.getOfficeRepresentatives() != null && command.getOfficeRepresentatives().size() > 0) {
            officeRepresentatives = objectMapper.writeValueAsString(command.getOfficeRepresentatives());
        }
        String vendorSubmissions = null;
        if (command.getVendorSubmissions() != null && command.getVendorSubmissions().size() > 0) {
            vendorSubmissions = objectMapper.writeValueAsString(command.getVendorSubmissions());
        }
        bidsOpenReport.setOfficeRepresentatives(officeRepresentatives);
        bidsOpenReport.setVendorSubmissions(vendorSubmissions);
        bidsOpenReportRepository.save(bidsOpenReport);

//        update bids vendor, bids base info
        BidsOpenReportCreateUpdateDto data = BidsOpenReportCreateUpdateDto.builder()
                .bidsOpenReportId(bidsOpenReport.getId())
                .actorId(actorId)
                .action(Constants.CMD_UPDATE)
                .bidsVendorCreateCommands(command.getBidsVendors())
                .bidsBaseInfoCreateUpdateCommands(command.getBidsBaseInfos())
                .build();
        applicationEventPublisher.publishEvent(new BidsOpenReportCreateUpdateEvent(companyId, data));
        return MapperUtils.map(bidsOpenReport, BidsOpenReportDto.class);
    }

    @Transactional
    public void cancelFinancialOpenReport(Long companyId, String biddingPackageCode, String task) {
        List<BidsOpenReport> financialOpenReports = bidsOpenReportRepository.filterByBiddingPackageAndTypeV2
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE,
                        List.of(BidsOpenReportTypeEnum.FINANCIAL_PROPOSAL_REPORT.getValue()),
                        BidsOpenReportStateEnum.APPROVED.getValue());
        Instant now = Instant.now();
        for (BidsOpenReport item : financialOpenReports) {
            item.setState(BidsOpenReportStateEnum.CANCELED.getValue());
            item.setBorState(BidsOpenReportStateEnum.CANCELED.getValue());
            item.setModifiedDate(now);
            item.setTask(task);
        }
        bidsOpenReportRepository.saveAll(financialOpenReports);
    }

    @Transactional
    public BidsOpenReport changeState(Long companyId, String actorId, Long id, BidsOpenReportStateCommand command) {
        Optional<BidsOpenReport> bidsOpenReportOptional = bidsOpenReportRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (bidsOpenReportOptional.isEmpty()) {
            throw new BusinessException("bids_open_report_not_found");
        }
        BidsOpenReport bidsOpenReport = bidsOpenReportOptional.get();

        boolean isExistNextState = stateService.checkNextState
                (com.xdp.utils.constant.Constants.BIDS_OPEN_LETTER,
                        com.xdp.utils.constant.Constants.BIDS_OPEN_LETTER, command.getNextState(), bidsOpenReport.getState());
        if (!isExistNextState) {
            throw new BusinessException("bidding_package_letter_state_invalid");
        }

        bidsOpenReport.setState(command.getNextState());

        if (BidsOpenReportStateEnum.PENDING.getValue().equals(command.getNextState())) {
            if (BidsOpenReportTypeEnum.BIDS_OPEN_REPORT.getValue().equals(bidsOpenReport.getType())) {
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_210.getValue())
                        .refType(BidsOpenReport.class.getSimpleName())
                        .refId(bidsOpenReport.getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                        .userId(bidsOpenReport.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                applicationEventPublisher.publishEvent(new AsyncUpdateCheckListEvent(this, companyId, 0, null, completeCheckListDto));
            } else if (BidsOpenReportTypeEnum.TECHNICAL_PROPOSAL_REPORT.getValue().equals(bidsOpenReport.getType())) {
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_220.getValue())
                        .refType(BidsOpenReport.class.getSimpleName())
                        .refId(bidsOpenReport.getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                        .userId(bidsOpenReport.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                applicationEventPublisher.publishEvent(new AsyncUpdateCheckListEvent(this, companyId, 0, null, completeCheckListDto));
            } else if (BidsOpenReportTypeEnum.FINANCIAL_PROPOSAL_REPORT.getValue().equals(bidsOpenReport.getType())) {
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_320.getValue())
                        .refType(BidsOpenReport.class.getSimpleName())
                        .refId(bidsOpenReport.getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                        .userId(bidsOpenReport.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                applicationEventPublisher.publishEvent(new AsyncUpdateCheckListEvent(this, companyId, 0, null, completeCheckListDto));
            }

        }
//        update state of bidding package
        if (BidsOpenReportStateEnum.APPROVED.getValue().equals(command.getNextState())) {
            if (BidsOpenReportTypeEnum.BIDS_OPEN_REPORT.getValue().equals(bidsOpenReport.getType())) {
                biddingPackageService.changeState(companyId, actorId, bidsOpenReport.getBiddingPackageCode(),
                        BiddingPackageEnum.REVIEW_BIDS.getValue(), null);
                // Check list
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_210.getValue())
                        .refType(BidsOpenReport.class.getSimpleName())
                        .refId(bidsOpenReport.getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.COMPLETED.getValue())
                        .userId(bidsOpenReport.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

                createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(bidsOpenReport.getBiddingPackageCode())
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_230.getValue())
                        .refType(EvaluationDocument.class.getSimpleName())
                        .refId(bidsOpenReport.getBiddingPackageCode())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(bidsOpenReport.getBiddingPackageCode())
                                .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, bidsOpenReport.getBiddingPackageCode()))
                                .build()
                        )
                        .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                        .masterUid(bidsOpenReport.getCreateBy())
                        .title("Tao HSMT/HSYC")
                        .involve(List.of(bidsOpenReport.getCreateBy()))
                        .build();


                CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                        .completeCommand(completeCheckListDto)
                        .createCommand(createCheckListDto)
                        .build();

                applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
            } else if (BidsOpenReportTypeEnum.TECHNICAL_PROPOSAL_REPORT.getValue().equals(bidsOpenReport.getType())) {
                biddingPackageService.changeState(companyId, actorId, bidsOpenReport.getBiddingPackageCode(),
                        BiddingPackageEnum.REVIEW_TECHNICAL_PROPOSAL.getValue(), null);
                // Check list
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_220.getValue())
                        .refType(BidsOpenReport.class.getSimpleName())
                        .refId(bidsOpenReport.getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.COMPLETED.getValue())
                        .userId(bidsOpenReport.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

                createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(bidsOpenReport.getBiddingPackageCode())
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_250.getValue())
                        .refType(BidsOpenReport.class.getSimpleName())
                        .refId(bidsOpenReport.getBiddingPackageCode())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(bidsOpenReport.getBiddingPackageCode())
                                .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, bidsOpenReport.getBiddingPackageCode()))
                                .build()
                        )
                        .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                        .masterUid(bidsOpenReport.getCreateBy())
                        .title("2 túi:+ Đánh giá tổng hợp /+ Tạo Báo cáo đánh giá HSĐXKT")
                        .involve(List.of(bidsOpenReport.getCreateBy()))
                        .build();


                CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                        .completeCommand(completeCheckListDto)
                        .createCommand(createCheckListDto)
                        .build();

                applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
            } else if (BidsOpenReportTypeEnum.FINANCIAL_PROPOSAL_REPORT.getValue().equals(bidsOpenReport.getType())) {
                biddingPackageService.changeState(companyId, actorId, bidsOpenReport.getBiddingPackageCode(),
                        BiddingPackageEnum.REVIEW_FINANCIAL_PROPOSAL.getValue(), null);

                // Check list
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_320.getValue())
                        .refType(BidsOpenReport.class.getSimpleName())
                        .refId(bidsOpenReport.getBiddingPackageCode())
                        .state(ObjectAssignStateEnum.COMPLETED.getValue())
                        .userId(bidsOpenReport.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();
                CheckListCreateCommand createCheckListDto = new CheckListCreateCommand();

                createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(bidsOpenReport.getBiddingPackageCode())
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_330.getValue())
                        .refType(EvaluationDocument.class.getSimpleName())
                        .refId(bidsOpenReport.getBiddingPackageCode())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(bidsOpenReport.getBiddingPackageCode())
                                .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(companyId, bidsOpenReport.getBiddingPackageCode()))
                                .build()
                        )
                        .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                        .masterUid(bidsOpenReport.getCreateBy())
                        .title("Trình ký TT/QĐ KQ Đánh giá kỹ thuật")
                        .involve(List.of(bidsOpenReport.getCreateBy()))
                        .build();


                CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                        .completeCommand(completeCheckListDto)
                        .createCommand(createCheckListDto)
                        .build();

                applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, companyId, 0, null, checkListCompleteAndCreateCommand));
            }
        }
        bidsOpenReport.setUpdateBy(actorId);
        bidsOpenReport.setModifiedDate(Instant.now());
        BidsOpenReport newBidsOpenReport = bidsOpenReportRepository.save(bidsOpenReport);

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", BidsOpenReport.class.getSimpleName());
            put("refId", id);
            put("state", newBidsOpenReport.getState());
            put("executedPerson", bidsOpenReport.getCreateBy());
            put("executedAt", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return newBidsOpenReport;
    }

    //@Transactional(readOnly = true)
    public List<BidsOpenReportDto> filterByBiddingPackage(Long companyId, String actorId, String biddingPackageCode, String type) {
        if (StringUtils.isEmpty(type)) {
            type = null;
        }
        List<BidsOpenReport> bidsOpenReports = bidsOpenReportRepository.filterByBiddingPackageAndType
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE, type);
        return MapperUtils.map(bidsOpenReports, BidsOpenReportDto.class);
    }

    @Transactional(readOnly = true)
    public List<BidsBaseInfoDto> findQuotationOfVendor(Long companyId, String biddingPackageCode, String reOffer) {
        List<BidsOpenReport> bidsOpenReports = bidsOpenReportRepository.filterByBiddingPackageAndTypeV2
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE, List.of(BidsOpenReportTypeEnum.BIDS_OPEN_REPORT.getValue(),
                                BidsOpenReportTypeEnum.FINANCIAL_PROPOSAL_REPORT.getValue(), BidsOpenReportTypeEnum.PRICE_RE_OFFER_REPORT.getValue()),
                        BidsOpenReportStateEnum.APPROVED.getValue());
        if (bidsOpenReports.isEmpty()) {
            throw new BusinessException("bids_open_report_not_approved");
        }
        List<String> typeOfBidsOpenReports = bidsOpenReports.stream().map(BidsOpenReport::getType).collect(Collectors.toList());
        BidsOpenReport bidsOpenReport = bidsOpenReports.get(0);
        if (typeOfBidsOpenReports.contains(BidsOpenReportTypeEnum.PRICE_RE_OFFER_REPORT.getValue())) {
            Optional<BidsOpenReport> bidsOpenReportOptional = bidsOpenReports
                    .stream()
                    .filter(o -> CompareUtil.compare(BidsOpenReportTypeEnum.PRICE_RE_OFFER_REPORT.getValue(), o.getType())
                            && CompareUtil.compare(o.getReOffer(), reOffer))
                    .findFirst();
            if (bidsOpenReportOptional.isPresent()) {
                bidsOpenReport = bidsOpenReportOptional.get();
            }
        }
        return bidsBaseInfoService.filterByBidsOpenReport(companyId, bidsOpenReport.getId() + "", true);
    }

    @Transactional(readOnly = true)
    public List<BidsBaseInfoDto> findBaseInfo(Long companyId, String biddingPackageCode, String type, String state, Boolean hasQuotation) {

        if (StringUtils.isEmpty(state)) {
            state = null;
        }

        if (StringUtils.isEmpty(type)) {
            type = BidsOpenReportTypeEnum.BIDS_OPEN_REPORT.getValue();
        }

        List<BidsOpenReport> bidsOpenReports = bidsOpenReportRepository.filterByBiddingPackageAndTypeV2(
                companyId, biddingPackageCode, Constants.ENTITY_ACTIVE, List.of(type), state);

        if (bidsOpenReports.isEmpty()) {
            LOGGER.info(String.format("Bids open report with type '%s' in bidding package '%s' is not approved", type, biddingPackageCode));
            return new ArrayList<>();
        }

        BidsOpenReport bidsOpenReport = bidsOpenReports.get(0);

        return bidsBaseInfoService.filterByBidsOpenReport(companyId, bidsOpenReport.getId() + "", hasQuotation);
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason) {
        // nothing
        BidsOpenReport bidsOpenReport = bidsOpenReportRepository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = BidsOpenReportStateEnum.APPROVED.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = BidsOpenReportStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = BidsOpenReportStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = BidsOpenReportStateEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = BidsOpenReportStateEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = BidsOpenReportStateEnum.RECALL.getValue();

        } else {
            // nexState = null;
        }
        if (nexState != null) {
            BidsOpenReportStateCommand eaState = BidsOpenReportStateCommand.builder().nextState(nexState).build();
            changeState(companyId, null, bidsOpenReport.getId(), eaState);

        }
    }

    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementPlanStateEnum.PENDING.getValue(), req); // 2 chờ phê duyệt
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementPlanStateEnum.REJECT.getValue(), req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, ProcurementPlanStateEnum.APPROVED.getValue(), req); // 3 phê duyệt
    }

    private final BiddingPackageRepository biddingPackageRepository;

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = bidsOpenReportRepository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new BidsOpenReport());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setBorState(stage);

        if (stage.equals(com.xdp.utils.constant.Constants.APPROVED)) {
            BiddingPackage biddingPackage = biddingPackageRepository
                    .findByCode(pr.getBiddingPackageCode())
                    .orElseThrow(() -> new RuntimeException("Bidding Package not found with code: " + pr.getBiddingPackageCode()));

            String vendorSelectionMethod = biddingPackage.getVendorSelectionMethod();
            String reportType = pr.getType();

            switch (vendorSelectionMethod) {
                case "VSM_ONE_PHASE_ONE_BRIEFCASE":
                    biddingPackage.setState(BiddingPackageEnum.REVIEW_BIDS.getValue());
                    break;
                case "VSM_ONE_PHASE_TWO_BRIEFCASE":
                    if (reportType.equalsIgnoreCase(BidsOpenReportTypeEnum.TECHNICAL_PROPOSAL_REPORT.getValue())) {
                        biddingPackage.setState(BiddingPackageEnum.REVIEW_TECHNICAL_PROPOSAL.getValue());
                    } else if (reportType.equalsIgnoreCase(BidsOpenReportTypeEnum.FINANCIAL_PROPOSAL_REPORT.getValue())) {
                        biddingPackage.setState(BiddingPackageEnum.REVIEW_FINANCIAL_PROPOSAL.getValue());
                    }
                    break;
                default:
                    throw new IllegalArgumentException("Invalid vendor selection method: " + vendorSelectionMethod);
            }

            biddingPackageRepository.save(biddingPackage);
        }


        bidsOpenReportRepository.save(pr);
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, com.xdp.utils.constant.Constants.CANCELED, req); // 3 phê duyệt
    }

    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

}
