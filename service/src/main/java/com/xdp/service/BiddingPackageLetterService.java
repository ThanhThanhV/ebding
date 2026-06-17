package com.xdp.service;

import com.google.gson.Gson;
import com.xdp.command.*;
import com.xdp.dto.BiddingPackageLetterDto;
import com.xdp.dto.CheckListPayloadDto;
import com.xdp.dto.PermissionResultDto;
import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.event.*;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;

import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.BiddingPackageLetterDecisionRepository;
import com.xdp.repository.BiddingPackageLetterRepository;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.utils.DateFormatter;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BiddingPackageLetterService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BiddingPackageLetterService.class);
    private final BiddingPackageLetterRepository biddingPackageLetterRepository;
    private final BiddingPackageLetterDecisionRepository biddingPackageLetterDecisionRepository;
    private final BiddingPackageService biddingPackageService;
    private final StateService stateService;
    private final BiddingDocumentService biddingDocumentService;
    private final BpLetterVendorService bpLetterVendorService;
    private final BiddingPackageVendorService biddingPackageVendorService;
    private final PermissionService permissionService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final TenderNoticeService tenderNoticeService;
    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    //@Transactional(readOnly = true)
    public Page<BiddingPackageLetterDto> filter(Long companyId, String userId, BpLetterCriteria criteria, List<String> type, Pageable pageable) throws ParseException {
        Page<BiddingPackageLetter> paged;
        List<BiddingPackageLetterDto> dto;

        PermissionResultDto perm = permissionService.checkPermission(companyId, userId, BiddingPackageLetter.class.getSimpleName());

        if (criteria == null) {
            paged = biddingPackageLetterRepository.filter(
                    companyId, null, null, null, null, null,1, null, 1,
                    perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                    perm.getBiddingPackages(),
                    pageable);
            dto = MapperUtils.map(paged.getContent(), BiddingPackageLetterDto.class);
            return new PageImpl<>(dto, pageable, paged.getTotalElements());
        }

        if (StringUtils.isEmpty(criteria.getQuery())) {
            criteria.setQuery(null);
        }

        if (criteria.getBiddingPackageCodes() == null || criteria.getBiddingPackageCodes().isEmpty()) {
            criteria.setBiddingPackageCodes(null);
        }

        if (criteria.getStates() == null || criteria.getStates().isEmpty()) {
            criteria.setStates(null);
        }

        if (criteria.getTypes() == null || criteria.getTypes().isEmpty()) {
            criteria.setTypes(null);
        }

        Instant fromDate = null;
        Instant toDate = null;

        if (!StringUtils.isEmpty(criteria.getFromDate())) {
            fromDate = DateFormatter.formatDate(criteria.getFromDate());
        }

        if (StringUtils.isNotBlank(criteria.getToDate())) {

            toDate = DateFormatter.formatDate(criteria.getToDate())
                    .plus(1, ChronoUnit.DAYS);
        }

        if (type != null && !type.isEmpty() && type.contains(Constants.PURCHASE_REGULAR)) {//goi mua sam se truyen type, goi thau thi khong
            paged = biddingPackageLetterRepository.filterForPurchaseRegular(companyId, criteria.getQuery(),
                    criteria.getBiddingPackageCodes(), criteria.getStates(), criteria.getTypes(), fromDate, 1, toDate, 1,
//                    perm.getFull(),
//                    perm.getAllowItems(),
//                    perm.getGroups(),
//                    perm.getFollow(),
//                    perm.getOrg(),
                    type,
                    pageable);
        } else {
            paged = biddingPackageLetterRepository.filter(companyId, criteria.getQuery(),
                    criteria.getBiddingPackageCodes(), criteria.getStates(), criteria.getTypes(), fromDate, 1, toDate, 1,
                    perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                    perm.getBiddingPackages(),
                    pageable);

        }

        dto = MapperUtils.map(paged.getContent(), BiddingPackageLetterDto.class);
        return new PageImpl<>(dto, pageable, paged.getTotalElements());
    }

    //@Transactional(readOnly = true)
    public Page<BiddingPackageLetterDto> filterV2(Long companyId, String userId, BpLetterCriteria criteria, Pageable pageable) throws ParseException {
        Page<BiddingPackageLetter> paged;
        List<BiddingPackageLetterDto> dto;

        PermissionResultDto perm = permissionService.checkPermission(companyId, userId, BiddingPackageLetter.class.getSimpleName());

        if (criteria == null) {
            paged = biddingPackageLetterRepository.filterV2(
                    companyId, null, null, null, null, null,1, null,1,
                    perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                    pageable);
            dto = MapperUtils.map(paged.getContent(), BiddingPackageLetterDto.class);
            return new PageImpl<>(dto, pageable, paged.getTotalElements());
        }

        if (StringUtils.isEmpty(criteria.getQuery())) {
            criteria.setQuery(null);
        }

        if (criteria.getBiddingPackageCodes() == null || criteria.getBiddingPackageCodes().isEmpty()) {
            criteria.setBiddingPackageCodes(null);
        }

        if (criteria.getStates() == null || criteria.getStates().isEmpty()) {
            criteria.setStates(null);
        }

        if (criteria.getTypes() == null || criteria.getTypes().isEmpty()) {
            criteria.setTypes(null);
        }

        Instant fromDate = null;
        Instant toDate = null;

        if (!StringUtils.isEmpty(criteria.getFromDate())) {
            fromDate = DateFormatter.formatDate(criteria.getFromDate());
        }

        if (StringUtils.isNotBlank(criteria.getToDate())) {
            toDate = DateFormatter.formatDate(criteria.getToDate())
                    .plus(1, ChronoUnit.DAYS);
        }

        paged = biddingPackageLetterRepository.filterV2(companyId, criteria.getQuery(),
                criteria.getBiddingPackageCodes(), criteria.getStates(), criteria.getTypes(), fromDate, 1, toDate, 1,
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                pageable);
        dto = MapperUtils.map(paged.getContent(), BiddingPackageLetterDto.class);
        return new PageImpl<>(dto, pageable, paged.getTotalElements());
    }

    //@Transactional(readOnly = true)
    public BiddingPackageLetterDto findOne(Long companyId, String userId, Long id) {
        Optional<BiddingPackageLetter> biddingPackageLetterOptional = biddingPackageLetterRepository.findByCompanyIdAndIdAndStatus
                (companyId, id, Constants.ENTITY_ACTIVE);
        if (biddingPackageLetterOptional.isEmpty()) {
            throw new BusinessException("bidding_package_letter_not_found");
        }
        BiddingPackageLetterDto dto = MapperUtils.map(biddingPackageLetterOptional.get(), BiddingPackageLetterDto.class);
        if (Constants.EXTENSION_LETTER.equals(dto.getType())) {
            List<BiddingPackageVendor> biddingPackageVendors = biddingPackageVendorService.filterByBiddingPackageLetter
                    (companyId, id);
            dto.setBiddingPackageVendors(biddingPackageVendors);

            List<BiddingPackageLetterDecision> decisions = biddingPackageLetterDecisionRepository.findByBiddingPackageLetterIdAndStatus(id, Constants.ENTITY_ACTIVE);
            dto.setDecisions(decisions);
        }
        dto.buildConfigWorkflow();
        return dto;
    }

    @Transactional
    public BiddingPackageLetterDto create(Long companyId, String userId, BpLetterCreateUpdateCommand command) {
        BiddingPackageLetter biddingPackageLetter = new BiddingPackageLetter();
        if (Constants.TENDER_INVITATION_LETTER.equals(command.getType())) {
            biddingPackageLetter = createOnlyActiveLetter(companyId, userId, command);
        } else if (Constants.PRICE_OFFER_LETTER.equals(command.getType())) {
            biddingPackageLetter = createOnlyActiveLetter(companyId, userId, command);

//            update contract type for bidding package
            biddingPackageService.changeContractType(companyId, command.getBiddingPackageCode(), command.getContractType());
        } else if (Constants.EXTENSION_LETTER.equals(command.getType())) {
            biddingPackageLetter = createExtensionLetter(companyId, userId, command);
        }

        //thay doi trang thai BiddingPackageShortenState rieng cho goi thau rut gon
        BiddingPackage biddingPackage = biddingPackageRepository.findByCode(command.getBiddingPackageCode())
                .orElseThrow(() -> new BusinessException("Bidding Package not found with code: " + command.getBiddingPackageCode()));
        if (BiddingTypeEnum.SHORT_TENDER.getValue().equalsIgnoreCase(biddingPackage.getBiddingType())) {
            biddingPackage.setBiddingPackageShortenState(BiddingPackageEnum.PUBLISHED.getValue());
            biddingPackageRepository.save(biddingPackage);
        }
        return MapperUtils.map(biddingPackageLetter, BiddingPackageLetterDto.class);
    }

    @Transactional
    public BiddingPackageLetterDto update(Long companyId, String userId, BpLetterCreateUpdateCommand command, Long id) {
        Optional<BiddingPackageLetter> biddingPackageLetterOptional =
                biddingPackageLetterRepository.findByCompanyIdAndIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
        if (biddingPackageLetterOptional.isEmpty()) {
            throw new BusinessException("bp_letter_not_found");
        }
        BiddingPackageLetter bpLetter = biddingPackageLetterOptional.get();
        List<String> validBpLetterStates = List.of(BpLetterStateEnum.NEW.getValue(), BpLetterStateEnum.REJECTED.getValue(),
                BpLetterStateEnum.RECALL.getValue());
        if (!validBpLetterStates.contains(bpLetter.getBplState())) {
            throw new BusinessException("bp_letter_has_invalid_state");
        }

        BiddingPackageLetter savedBpLetter = process(companyId, userId, command, bpLetter);

//            update contract type for bidding package
        if (Constants.PRICE_OFFER_LETTER.equals(bpLetter.getType())) {
            biddingPackageService.changeContractType(companyId, command.getBiddingPackageCode(), command.getContractType());
        }
        return MapperUtils.map(savedBpLetter, BiddingPackageLetterDto.class);
    }

    @Transactional
    public BiddingPackageLetterDto changeState(Long companyId, String actorId, Long id, BpLetterStateCommand command) {
        Optional<BiddingPackageLetter> biddingPackageLetterOptional =
                biddingPackageLetterRepository.findByCompanyIdAndIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
        if (biddingPackageLetterOptional.isEmpty()) {
            throw new BusinessException("bp_letter_not_found");
        }
        BiddingPackageLetter biddingPackageLetter = biddingPackageLetterOptional.get();
        if (actorId == null) {
            actorId = biddingPackageLetter.getCreateBy();
        }
        if (biddingPackageLetter.getState().equals(command.getNextState())) {
            return MapperUtils.map(biddingPackageLetter, BiddingPackageLetterDto.class);
        }

        boolean isExistNextState = stateService.checkNextState(
                Constants.BIDDING_PACKAGE_LETTER,
                Constants.BIDDING_PACKAGE_LETTER,
                command.getNextState(),
                biddingPackageLetter.getState());
        if (!isExistNextState) {
            throw new BusinessException("bidding_package_letter_state_invalid");
        }

        Instant now = Instant.now();
        if (BpLetterStateEnum.PENDING.getValue().equals(command.getNextState())) {
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_170.getValue())
                    .refType(BiddingPackageLetter.class.getSimpleName())
                    .refId(biddingPackageLetter.getBiddingPackageCode())
                    .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                    .userId(biddingPackageLetter.getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();
            applicationEventPublisher.publishEvent(new AsyncUpdateCheckListEvent(this, companyId, 0, null, completeCheckListDto));
        }

        if (BpLetterStateEnum.APPROVED.getValue().equals(command.getNextState())) {
            CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                    .type(CheckListTypeEnum.CHECK_LIST_TYPE_170.getValue())
                    .refType(BiddingPackageLetter.class.getSimpleName())
                    .refId(biddingPackageLetter.getBiddingPackageCode())
                    .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                    .userId(biddingPackageLetter.getCreateBy())
                    .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                    .build();
            applicationEventPublisher.publishEvent(new AsyncCompleteCheckListEvent(this, companyId, 0, null, completeCheckListDto));
        }
//        update bidding open time, bidding close time to bidding document
        if (BpLetterStateEnum.APPROVED.getValue().equals(command.getNextState())) {
            if (Constants.TENDER_INVITATION_LETTER.equals(biddingPackageLetter.getType())) {
                biddingDocumentService.updateOpenCloseBiddingDate
                        (biddingPackageLetter.getBiddingPackageCode(), Constants.TENDER_INVITATION_LETTER,
                                biddingPackageLetter.getClosedBiddingDate(), biddingPackageLetter.getOpenedBiddingDate(),
                                now, null);
            }
            if (Constants.PRICE_OFFER_LETTER.equals(biddingPackageLetter.getType())) {
                biddingPackageService.updateOpenAndCloseTime(companyId, biddingPackageLetter.getBiddingPackageCode(),
                        biddingPackageLetter.getDeadlineRfqReply(), null, null,
                        now, null);
                // tạo kế hoạch lựa chọn nhà thầu (ảo) cho hình thức đàm phán trực tiếp < 50tr
//                StaticContextAccessor.getBean(VendorSelectionPlanService.class).createVirtualPlanDirectFromPackage(
//                        companyId, actorId, biddingPackageLetter.getBiddingPackageCode());
            }
            if (Constants.EXTENSION_LETTER.equals(biddingPackageLetter.getType())) {
                Long latestExtensionNumber = Constants.INIT_EXTENSION_NUMBER;
                List<BiddingPackageLetter> biddingPackageLetters = biddingPackageLetterRepository.filterApprovedExtensionLetter
                        (companyId, biddingPackageLetter.getBiddingPackageCode());
                if (biddingPackageLetters.size() > 0) {
                    Long currentExtensionNumber = biddingPackageLetters.get(0).getExtensionNumber();
                    List<Long> idsOfExtendLetters = biddingPackageLetters.stream()
                            .map(BiddingPackageLetter::getId)
                            .collect(Collectors.toList());

                    String currentNumber = currentExtensionNumber == null ?
                            "0" : currentExtensionNumber.toString();
                    LOGGER.info(String.format("currentExtensionNumber '%s' in bidding package '%s' ", currentNumber, biddingPackageLetter.getBiddingPackageCode()));

                    if (!idsOfExtendLetters.contains(id)) {
                        latestExtensionNumber = currentExtensionNumber == null ?
                                Constants.INIT_EXTENSION_NUMBER :
                                currentExtensionNumber + 1;
                    }
                    LOGGER.info(String.format("latestExtensionNumber '%s' in bidding package '%s' ", latestExtensionNumber.toString(), biddingPackageLetter.getBiddingPackageCode()));
                } else {
                    LOGGER.info(String.format("when approving the first extension letter in bidding package '%s' ", biddingPackageLetter.getBiddingPackageCode()));
                    latestExtensionNumber = latestExtensionNumber + 1;
                }
                biddingPackageLetter.setExtensionNumber(latestExtensionNumber);

                CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(biddingPackageLetter.getBiddingPackageCode())
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_180.getValue())
                        .refType(BiddingPackage.class.getSimpleName())
                        .refId(biddingPackageLetter.getBiddingPackageCode())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(biddingPackageLetter.getBiddingPackageCode())
                                .build()
                        )
                        .requireDone(Constants.REQUIRE_ALL)
                        .masterUid(biddingPackageLetter.getCreateBy())
                        .title("Mở thầu")
                        .involve(List.of(biddingPackageLetter.getCreateBy()))
                        .build();
                applicationEventPublisher.publishEvent(new AsyncCreateCheckListEvent(this, companyId, 0, null, createCheckListDto));

//                update info for relate bidding package
                biddingPackageService.updateInfoRelateExtensionLetter(companyId, actorId, biddingPackageLetter.getBiddingPackageCode(),
                        biddingPackageLetter.getNewCloseBiddingDate(), biddingPackageLetter.getNewOpenedBiddingDate(),
                        latestExtensionNumber);
            }
        }
        biddingPackageLetter.setState(command.getNextState());
        biddingPackageLetter.setModifiedDate(now);
        biddingPackageLetter.setUpdateBy(actorId);
        biddingPackageLetterRepository.save(biddingPackageLetter);

        HashMap<String, Object> changeCmd = new HashMap<>() {{
            put("refType", BiddingPackageLetter.class.getSimpleName());
            put("refId", id);
            put("state", biddingPackageLetter.getState());
            put("executedPerson", biddingPackageLetter.getCreateBy());
            put("executedAt", Instant.now());
        }};
        applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, companyId, 0, "AsyncChangeStateEvent", changeCmd));

        return MapperUtils.map(biddingPackageLetter, BiddingPackageLetterDto.class);
    }

    private BiddingPackageLetter createExtensionLetter(Long companyId, String userId,
                                                       BpLetterCreateUpdateCommand command) {
        List<BiddingPackageLetter> biddingPackageLetters = biddingPackageLetterRepository.filterExtensionLetter
                (companyId, command.getBiddingPackageCode(), Constants.EXTENSION_LETTER);
        List<String> states = List.of(BpLetterStateEnum.CANCELED.getValue(), BpLetterStateEnum.APPROVED.getValue());
        List<BiddingPackageLetter> extensionLetter = biddingPackageLetters.stream().filter(item -> !states.contains(item
                .getState())).collect(Collectors.toList());
        if (extensionLetter.size() > 0) {
            throw new BusinessException("extension_letter_exists");
        }
//        validate new close time, new open time
        Optional<BiddingPackageLetter> latestExtensionLetterOptional = biddingPackageLetters.stream()
                .filter(item -> BpLetterStateEnum.APPROVED.getValue().equals(item.getState()))
                .findFirst();
        if (latestExtensionLetterOptional.isPresent()) {
            BiddingPackageLetter latestExtensionLetter = latestExtensionLetterOptional.get();
            if (latestExtensionLetter.getNewCloseBiddingDate() != null && command.getNewCloseBiddingDate() != null &&
                    latestExtensionLetter.getNewCloseBiddingDate().isAfter(command.getNewCloseBiddingDate())) {
                throw new BusinessException(String.format("New close time needs greater than latest new close time '%s'",
                        latestExtensionLetter.getNewCloseBiddingDate()));
            }
            if (latestExtensionLetter.getNewOpenedBiddingDate() != null && command.getNewOpenedBiddingDate() != null &&
                    latestExtensionLetter.getNewOpenedBiddingDate().isAfter(command.getNewOpenedBiddingDate())) {
                throw new BusinessException(String.format("New open time needs greater than or equal latest new open time '%s'",
                        latestExtensionLetter.getNewOpenedBiddingDate()));
            }
        }
        BiddingPackageLetter biddingPackageLetter = build(companyId, userId, command);
        bpLetterVendorService.create(companyId, biddingPackageLetter.getId(), command.getBiddingPackageVendorIds());

        return biddingPackageLetter;
    }

    //    create tender invitation letter, price offer letter
//    a bidding package can have only one active invitation letter, price offer letter
    private BiddingPackageLetter createOnlyActiveLetter(Long companyId, String userId,
                                                        BpLetterCreateUpdateCommand command) {
        boolean isExists = biddingPackageLetterRepository.existsByCompanyIdAndBiddingPackageCodeAndStatusAndBplStateNotAndType
                (companyId, command.getBiddingPackageCode(), Constants.ENTITY_ACTIVE, BpLetterStateEnum.CANCELED.getValue(), command.getType());
        if (isExists) {
            throw new BusinessException("bp_have_active_letter");
        }
        return build(companyId, userId, command);
    }

    private BiddingPackageLetter process(Long companyId, String userId, BpLetterCreateUpdateCommand command,
                                         BiddingPackageLetter bpLetter) {
        if (Constants.TENDER_INVITATION_LETTER.equals(bpLetter.getType())) {
            bpLetter.setDescription(command.getDescription());
            bpLetter.setRemark(command.getRemark());
            bpLetter.setClosedBiddingDate(command.getClosedBiddingDate());
            bpLetter.setOpenedBiddingDate(command.getOpenedBiddingDate());
            bpLetter.setRecipient(command.getRecipient());
            bpLetter.setModifiedDate(Instant.now());
            bpLetter.setNoteBaseAndAdditional(command.getNoteBaseAndAdditional());
            bpLetter.setUpdateBy(userId);
            bpLetter.setNoteLeader(command.getNoteLeader());
            bpLetter.setNoteDeputyManager(command.getNoteDeputyManager());
            bpLetter.setEffectiveRfqTime(command.getEffectiveRfqTime());
            bpLetter.setAddressRequirement(command.getAddressRequirement());
            bpLetter.setDeadlinePaymentRequirement(command.getDeadlinePaymentRequirement());
            bpLetter.setContact(command.getContact());
            bpLetter.setReceiveLocation(command.getReceiveLocation());
            bpLetter.setCurrencyCode(command.getCurrencyCode());
            bpLetter.setBuyerUnit(command.getBuyerUnit());
            bpLetter.setRfqRemark(command.getRfqRemark());
            bpLetter.setPasswordSupplyTime(command.getPasswordSupplyTime());
            bpLetter.setDeliveryRequirement(command.getDeliveryRequirement());
            bpLetter.setSubmitApplicationMethod(command.getSubmitApplicationMethod());

        } else if (Constants.PRICE_OFFER_LETTER.equals(bpLetter.getType())) {
//            update price offer letter
            if (!bpLetter.getBiddingPackageCode().equals(command.getBiddingPackageCode())) {
                boolean isExists = biddingPackageLetterRepository.existsByCompanyIdAndBiddingPackageCodeAndStatusAndBplStateNotAndType
                        (companyId, command.getBiddingPackageCode(), Constants.ENTITY_ACTIVE,
                                BpLetterStateEnum.CANCELED.getValue(), command.getType());
                if (isExists) {
                    throw new BusinessException("bp_have_active_letter");
                }
            }
            bpLetter.setBiddingPackageCode(command.getBiddingPackageCode());
            bpLetter.setBiddingPackageName(command.getBiddingPackageName());
            bpLetter.setContact(command.getContact());
            bpLetter.setBuyerUnit(command.getBuyerUnit());
            bpLetter.setDescription(command.getDescription());
            bpLetter.setRemark(command.getRemark());
            bpLetter.setCurrencyCode(command.getCurrencyCode());
            bpLetter.setModifiedDate(Instant.now());
            bpLetter.setUpdateBy(userId);
            bpLetter.setDeliveryRequirement(command.getDeliveryRequirement());
            bpLetter.setAddressRequirement(command.getAddressRequirement());
            bpLetter.setDeadlinePaymentRequirement(command.getDeadlinePaymentRequirement());
            bpLetter.setRfqRemark(command.getRfqRemark());
            bpLetter.setDeadlineRfqReply(command.getDeadlineRfqReply());
            bpLetter.setEffectiveRfqTime(command.getEffectiveRfqTime());
            bpLetter.setPasswordSupplyTime(command.getPasswordSupplyTime());
            bpLetter.setContractType(command.getContractType());
            bpLetter.setReceiveLocation(command.getReceiveLocation());
            bpLetter.setContact(command.getContact());
            bpLetter.setNoteLeader(command.getNoteLeader());
            bpLetter.setNoteDeputyManager(command.getNoteDeputyManager());
            bpLetter.setNoteBaseAndAdditional(command.getNoteBaseAndAdditional());
            bpLetter.setReportNumber(command.getReportNumber());
            bpLetter.setSubmitApplicationMethod(command.getSubmitApplicationMethod());
        } else if (Constants.EXTENSION_LETTER.equals(bpLetter.getType())) {
            bpLetter.setNewCloseBiddingDate(command.getNewCloseBiddingDate());
            bpLetter.setNewOpenedBiddingDate(command.getNewOpenedBiddingDate());
            bpLetter.setNewEffectiveBiddingDocumentTime(command.getNewEffectiveBiddingDocumentTime());
            bpLetter.setNewEffectiveBiddingDocumentUnit(command.getNewEffectiveBiddingDocumentUnit());
            bpLetter.setNewBidEffectiveCoverTime(command.getNewBidEffectiveCoverTime());
            bpLetter.setNewBidEffectiveCoverUnit(command.getNewBidEffectiveCoverUnit());
            bpLetter.setReport(command.getReport());
            bpLetter.setExtensionReason(command.getExtensionReason());
            bpLetter.setDescription(command.getDescription());
            bpLetter.setRecipient(command.getRecipient());
            bpLetter.setNoteLeader(command.getNoteLeader());
            bpLetter.setNoteDeputyManager(command.getNoteDeputyManager());
            bpLetter.setAuthorLevel(command.getAuthorLevel());
            bpLetter.setNoteBaseAndAdditional(command.getNoteBaseAndAdditional());
            bpLetter.setReportNumber(command.getReportNumber());
            bpLetter.setSubmitApplicationMethod(command.getSubmitApplicationMethod());
        }

        //remove and create new decisions

        if (Constants.EXTENSION_LETTER.equals(command.getType())) {
//            TODO temp comment code
            if (command.getDecisions() != null && command.getDecisions().size() > 0) {
                biddingPackageLetterDecisionRepository.deleteByBiddingPackageLetterId(bpLetter.getId());
                List<BiddingPackageLetterDecision> decisions = new ArrayList<>();
                for (BiddingPackageLetterDecisionCommand i : command.getDecisions()) {
                    BiddingPackageLetterDecision decision = BiddingPackageLetterDecision.builder()
                            .companyId(companyId)
                            .biddingPackageCode(command.getBiddingPackageCode())
                            .biddingPackageLetterId(bpLetter.getId())
                            .decisionId(i.getDecisionId())
                            .decisionRefNo(i.getDecisionRefNo())
                            .authorizationLevel(i.getAuthorizationLevel())
                            .approvedDate(i.getApprovedDate())
                            .description(i.getDescription())
                            .teamType(i.getTeamType()) // tổ chuyên gia hoặc căn cứ chung
                            .type(i.getType()) // Công Văn, Quyết Định
                            .build();
                    decisions.add(decision);
                }
                biddingPackageLetterDecisionRepository.saveAll(decisions);
            }
        }

        return biddingPackageLetterRepository.save(bpLetter);
    }

    private BiddingPackageLetter build(Long companyId, String userId, BpLetterCreateUpdateCommand command) {
        BiddingPackageLetter builder = new BiddingPackageLetter();

        if (Constants.TENDER_INVITATION_LETTER.equals(command.getType())) {
            builder = BiddingPackageLetter.builder()
                    .companyId(companyId)
                    .code(generateCode(command.getType()))
                    .description(command.getDescription())
                    .biddingPackageCode(command.getBiddingPackageCode())
                    .biddingPackageName(command.getBiddingPackageName())
                    .closedBiddingDate(command.getClosedBiddingDate())
                    .openedBiddingDate(command.getOpenedBiddingDate())
                    .bidCoverValue(command.getBidCoverValue())
                    .bidCoverUnit(command.getBidCoverUnit())
                    .recipient(command.getRecipient())
                    .effectiveBiddingDocumentTime(command.getEffectiveBiddingDocumentTime())
                    .effectiveBiddingDocumentUnit(command.getEffectiveBiddingDocumentUnit())
                    .bidEffectiveCoverTime(command.getBidEffectiveCoverTime())
                    .bidEffectiveCoverUnit(command.getBidEffectiveCoverUnit())
                    .buyerUnit(command.getBuyerUnit())
                    .remark(command.getRemark())
                    .type(command.getType())
                    .divisionRefNos(command.getDivisionRefNos())
                    .prNumbers(command.getPrNumbers())
                    .createBy(userId)
                    .noteLeader(command.getNoteLeader())
                    .noteDeputyManager(command.getNoteDeputyManager())
                    .state(BpLetterStateEnum.NEW.getValue())
                    .bplState(BpLetterStateEnum.NEW.getValue())
                    .noteBaseAndAdditional(command.getNoteBaseAndAdditional())
                    .reportNumber(command.getReportNumber())
                    .currencyCode(command.getCurrencyCode())
                    .remark(command.getRemark())
                    .deliveryRequirement(command.getDeliveryRequirement())
                    .addressRequirement(command.getAddressRequirement())
                    .deadlinePaymentRequirement(command.getDeadlinePaymentRequirement())
                    .rfqRemark(command.getRfqRemark())
                    .effectiveRfqTime(command.getEffectiveRfqTime())
                    .passwordSupplyTime(command.getPasswordSupplyTime())
                    .receiveLocation(command.getReceiveLocation())
                    .contact(command.getContact())
                    .submitApplicationMethod(command.getSubmitApplicationMethod())
                    .build();
        } else if (Constants.PRICE_OFFER_LETTER.equals(command.getType())) {
            builder = BiddingPackageLetter.builder()
                    .companyId(companyId)
                    .code(generateCode(command.getType()))
                    .description(command.getDescription())
                    .biddingPackageCode(command.getBiddingPackageCode())
                    .biddingPackageName(command.getBiddingPackageName())
                    .contractType(command.getContractType())
                    .remark(command.getRemark())
                    .currencyCode(command.getCurrencyCode())
                    .buyerUnit(command.getBuyerUnit())
                    .type(command.getType())
                    .deliveryRequirement(command.getDeliveryRequirement())
                    .addressRequirement(command.getAddressRequirement())
                    .deadlinePaymentRequirement(command.getDeadlinePaymentRequirement())
                    .rfqRemark(command.getRfqRemark())
                    .deadlineRfqReply(command.getDeadlineRfqReply())
                    .effectiveRfqTime(command.getEffectiveRfqTime())
                    .passwordSupplyTime(command.getPasswordSupplyTime())
                    .contractType(command.getContractType())
                    .createBy(userId)
                    .state(BpLetterStateEnum.NEW.getValue())
                    .bplState(BpLetterStateEnum.NEW.getValue())
                    .receiveLocation(command.getReceiveLocation())
                    .contact(command.getContact())
                    .divisionRefNos(command.getDivisionRefNos())
                    .prNumbers(command.getPrNumbers())
                    .noteLeader(command.getNoteLeader())
                    .noteDeputyManager(command.getNoteDeputyManager())
                    .noteBaseAndAdditional(command.getNoteBaseAndAdditional())
                    .reportNumber(command.getReportNumber())
                    .submitApplicationMethod(command.getSubmitApplicationMethod())
                    .build();
        } else if (Constants.EXTENSION_LETTER.equals(command.getType())) {
            Long latestExtensionNumber = Constants.INIT_EXTENSION_NUMBER;
            List<BiddingPackageLetter> biddingPackageLetters = biddingPackageLetterRepository.filterApprovedExtensionLetter
                    (companyId, command.getBiddingPackageCode());
            if (biddingPackageLetters.size() > 0 && biddingPackageLetters.get(0).getExtensionNumber() != null) {
                latestExtensionNumber = biddingPackageLetters.get(0).getExtensionNumber();
            }
            builder = BiddingPackageLetter.builder()
                    .companyId(companyId)
                    .code(generateCode(command.getType()))
                    .description(command.getDescription())
                    .biddingPackageCode(command.getBiddingPackageCode())
                    .biddingPackageName(command.getBiddingPackageName())
                    .closedBiddingDate(command.getClosedBiddingDate())
                    .newCloseBiddingDate(command.getNewCloseBiddingDate())
                    .openedBiddingDate(command.getOpenedBiddingDate())
                    .newOpenedBiddingDate(command.getNewOpenedBiddingDate())
                    .portalOnPublishDate(command.getPortalOnPublishDate())
                    .newEffectiveBiddingDocumentTime(command.getNewEffectiveBiddingDocumentTime())
                    .newEffectiveBiddingDocumentUnit(command.getNewEffectiveBiddingDocumentUnit())
                    .newBidEffectiveCoverTime(command.getNewBidEffectiveCoverTime())
                    .newBidEffectiveCoverUnit(command.getNewBidEffectiveCoverUnit())
                    .recipient(command.getRecipient())
                    .effectiveBiddingDocumentTime(command.getEffectiveBiddingDocumentTime())
                    .effectiveBiddingDocumentUnit(command.getEffectiveBiddingDocumentUnit())
                    .bidEffectiveCoverTime(command.getBidEffectiveCoverTime())
                    .bidEffectiveCoverUnit(command.getBidEffectiveCoverUnit())
                    .extensionReason(command.getExtensionReason())
                    .report(command.getReport())
                    .buyerUnit(command.getBuyerUnit())
                    .remark(command.getRemark())
                    .type(command.getType())
                    .biddingType(command.getBiddingType())
                    .createBy(userId)
                    .state(BpLetterStateEnum.NEW.getValue())
                    .bplState(BpLetterStateEnum.NEW.getValue())
                    .divisionRefNos(command.getDivisionRefNos())
                    .prNumbers(command.getPrNumbers())
                    .extensionNumber(latestExtensionNumber)
                    .noteLeader(command.getNoteLeader())
                    .noteDeputyManager(command.getNoteDeputyManager())
                    .authorLevel(command.getAuthorLevel())
                    .biddingDocumentPublish(command.getBiddingDocumentPublish())
                    .noteBaseAndAdditional(command.getNoteBaseAndAdditional())
                    .reportNumber(command.getReportNumber())
                    .submitApplicationMethod(command.getSubmitApplicationMethod())
                    .build();
        } else {
            throw new BusinessException(BusinessCode.cannot_create_update_bidding_package_letter);
        }
        if (command.getVendorDtos() != null) {
            builder.setVendorDtos(new Gson().toJson(command.getVendorDtos()));
        }

        BiddingPackageLetter result = biddingPackageLetterRepository.save(builder);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                BiddingPackageLetter.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(result).getMap());
        workflowService.startRequest(RequestContext.of(companyId, userId), result.getId(), entityName, entityName, builder.getBiddingPackageName(), variables);

        if (Constants.EXTENSION_LETTER.equals(command.getType())) {
//            TODO temp comment code
            if (command.getDecisions() != null && command.getDecisions().size() > 0) {
                List<BiddingPackageLetterDecision> decisions = new ArrayList<>();
                for (BiddingPackageLetterDecisionCommand i : command.getDecisions()) {
                    BiddingPackageLetterDecision decision = BiddingPackageLetterDecision.builder()
                            .biddingPackageCode(command.getBiddingPackageCode())
                            .biddingPackageLetterId(result.getId())
                            .decisionId(i.getDecisionId())
                            .decisionRefNo(i.getDecisionRefNo())
                            .authorizationLevel(i.getAuthorizationLevel())
                            .approvedDate(i.getApprovedDate())
                            .description(i.getDescription())
                            .teamType(i.getTeamType()) // tổ chuyên gia hoặc căn cứ chung
                            .type(i.getType()) // Công Văn, Quyết Định
                            .build();
                    decisions.add(decision);
                }
                biddingPackageLetterDecisionRepository.saveAll(decisions);
            }
        }
        return result;
    }

    private String generateCode(@NonNull String type) {
        Date now = Date.from(Instant.now());
        String code;
        switch (type) {
            case Constants.TENDER_INVITATION_LETTER:
                code = Constants.CVMT + "_" + now.getTime();
                break;
            case Constants.EXTENSION_LETTER:
                code = Constants.CVGH + "_" + now.getTime();
                break;
            case Constants.PRICE_OFFER_LETTER:
                code = Constants.CVCG + "_" + now.getTime();
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + type);
        }
        return code;
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason) {
        BiddingPackageLetter biddingPackageLetter = biddingPackageLetterRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = BpLetterStateEnum.APPROVED.getValue();

        } else if (state == EOStateEnum.REJECTED) {
            nexState = BpLetterStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.CANCELED) {
            nexState = BpLetterStateEnum.CANCELED.getValue();

        } else if (state == EOStateEnum.SIGNING) {
            nexState = BpLetterStateEnum.PENDING.getValue();

        } else if (state == EOStateEnum.RETURNED) {
            nexState = BpLetterStateEnum.REJECTED.getValue();

        } else if (state == EOStateEnum.DRAFT) {
            nexState = BpLetterStateEnum.RECALL.getValue();

        } else {
            // policyState = null;
        }
        if (nexState != null) {
            BpLetterStateCommand eaState = BpLetterStateCommand.builder().nextState(nexState).build();
            changeState(companyId, null, biddingPackageLetter.getId(), eaState);

            // send mail
            if (state == EOStateEnum.APPROVED) {
                HashMap<String, Object> cmd = new HashMap<>() {{
                    put("biddingPackageCode", biddingPackageLetter.getBiddingPackageCode());
                }};

                applicationEventPublisher.publishEvent(new AsyncChangeExtensionLetterEvent(this, companyId, 0, "AsyncChangeExtensionLetterEvent", cmd));

            }
        }
    }

    public void cancelIfNotCompleteYetByPackage(Long companyId, String biddingPackageCode) {
        List<String> states = List.of(
                BpLetterStateEnum.NEW.getValue(),
                BpLetterStateEnum.PENDING.getValue(),
                BpLetterStateEnum.RECALL.getValue()
        );
        List<BiddingPackageLetter> biddingPackageLetters = biddingPackageLetterRepository
                .findAllByCompanyIdAndBiddingPackageCodeAndBplStateInAndStatus(companyId, biddingPackageCode, states,
                        Constants.ENTITY_ACTIVE);

        if (biddingPackageLetters.size() > 0) {
            BpLetterStateCommand eaState = BpLetterStateCommand.builder().nextState(BpLetterStateEnum.CANCELED.getValue()).build();

            for (BiddingPackageLetter biddingPackageLetter : biddingPackageLetters) {
                changeState(companyId, null, biddingPackageLetter.getId(), eaState);
            }
        }
    }

    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.PENDING, req); // 2 chờ phê duyệt
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.REJECT, req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.APPROVED, req); // 3 phê duyệt
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, Constants.CANCELED, req); // 3 phê duyệt
    }

    private final BiddingPackageRepository biddingPackageRepository;

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = biddingPackageLetterRepository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new BiddingPackageLetter());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setState(stage);
        pr.setBplState(stage);
        biddingPackageLetterRepository.save(pr);
        if (stage.equalsIgnoreCase(Constants.APPROVED)) {
            BiddingPackage biddingPackage = biddingPackageRepository.findByCode(pr.getBiddingPackageCode()).orElseThrow(
                    () -> new RuntimeException("Bidding package not found with code: " + pr.getBiddingPackageCode())
            );
            if (Constants.TENDER_INVITATION_LETTER.equalsIgnoreCase(pr.getType())) {
                biddingPackage.setCloseTime(pr.getClosedBiddingDate());
                biddingPackage.setOpenTime(pr.getOpenedBiddingDate());
            }else{

//            biddingPackage.setNewCloseTime(pr.getNewCloseBiddingDate());
//            biddingPackage.setNewOpenTime(pr.getNewOpenedBiddingDate());
                biddingPackage.setCloseTime(pr.getDeadlineRfqReply());
                biddingPackage.setOpenTime(pr.getOpenedBiddingDate());
//            biddingPackage.setState(BiddingPackageEnum.EXTEND.getValue());
            }
            biddingPackageRepository.save(biddingPackage);
        }
    }
}
