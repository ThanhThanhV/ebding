package com.xdp.service;

import com.xdp.command.*;
import com.xdp.dto.*;
import com.xdp.event.AsyncCompleteAndCreateCheckListEvent;
import com.xdp.event.AsyncUpdateCheckListEvent;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


@Service
@Slf4j
public class BiddingDocumentService extends BaseService<BiddingDocument, Long, BiddingDocumentRepository> {

    private final BiddingDocumentPartRepository biddingDocumentPartRepository;
    private final EvaluationFormRepository evaluationFormRepository;
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private final AppraisalBiddingDocumentRepository appraisalBiddingDocumentRepository;

    private final PolicyAndDeployService policyAndDeployService;

    private final StateService stateService;
    private final BiddingPackageService biddingPackageService;
    private final EvaluationFormService evaluationFormService;
    private final PermissionService permissionService;

    private final ApplicationEventPublisher applicationEventPublisher;
    private final WorkflowService workflowService;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final PolicyDeployAndVendorRepository policyDeployAndVendorRepository;
    private EvaluationFormV2Service evaluationFormV2Service;

    public BiddingDocumentService(BiddingDocumentRepository repository, BiddingDocumentPartRepository biddingDocumentPartRepository, EvaluationFormRepository evaluationFormRepository, VendorSelectionPlanRepository vendorSelectionPlanRepository, AppraisalBiddingDocumentRepository appraisalBiddingDocumentRepository, PolicyAndDeployService policyAndDeployService, StateService stateService, BiddingPackageService biddingPackageService, EvaluationFormService evaluationFormService, PermissionService permissionService, ApplicationEventPublisher applicationEventPublisher, WorkflowService workflowService, DataProcessAutoCallRepo dataProcessAutoCallRepo, PolicyDeployAndVendorRepository policyDeployAndVendorRepository, EvaluationFormV2Service evaluationFormV2Service) {
        super(repository);
        this.biddingDocumentPartRepository = biddingDocumentPartRepository;
        this.evaluationFormRepository = evaluationFormRepository;
        this.vendorSelectionPlanRepository = vendorSelectionPlanRepository;
        this.appraisalBiddingDocumentRepository = appraisalBiddingDocumentRepository;
        this.policyAndDeployService = policyAndDeployService;
        this.stateService = stateService;
        this.biddingPackageService = biddingPackageService;
        this.evaluationFormService = evaluationFormService;
        this.permissionService = permissionService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.workflowService = workflowService;
        this.dataProcessAutoCallRepo = dataProcessAutoCallRepo;
        this.policyDeployAndVendorRepository = policyDeployAndVendorRepository;
        this.evaluationFormV2Service = evaluationFormV2Service;
    }

    public void validateEvaluationForm(EvaluationFormV2Command evaluationForm) throws BusinessException {
        if (evaluationForm == null) {
            throw new BusinessException(BusinessCode.evaluation_form_not_null);
        }
    }

    @Transactional
    public BiddingDocument createBiddingDocument(Long cid, String uid, BiddingDocumentCreateCommand command) {
        validateEvaluationForm(command.getEvaluationForm());

        boolean isExistsVendor = vendorSelectionPlanRepository.existsByCompanyIdAndBiddingPackageCodeAndVspStateAndStatus(
                cid, command.getBiddingCode(),  VspStateEnum.APPROVED.getValue(),
                com.xdp.lib.utils.Constants.ENTITY_ACTIVE);

        if (!isExistsVendor) {
            throw new BusinessException(BusinessCode.bidding_package_not_have_bidding_method);
        }

        List<BiddingDocument> biddingDocumentOptional = repository.findAllByBiddingIdAndStateInAndStatus(command.getBiddingId(),
                Set.of(Constants.NEW_BIDDING_DOCUMENT, Constants.PENDING_BIDDING_DOCUMENT, Constants.APPROVED_BIDDING_DOCUMENT,
                        Constants.REJECT_BIDDING_DOCUMENT, Constants.RETRIEVE_BIDDING_DOCUMENT, Constants.ADJUST_BIDDING_DOCUMENT), Constants.ENTITY_ACTIVE);

        if (biddingDocumentOptional.size() > 0) {
            throw new BusinessException(BusinessCode.bidding_document_is_existed);
        }

        BiddingDocument biddingDocument;
        List<BiddingDocumentPart> list = new ArrayList<>();

        biddingDocument = MapperUtils.map(command, BiddingDocument.class);
        biddingDocument.setCreateBy(uid);
        biddingDocument.setUpdateBy(uid);
        biddingDocument.setCompanyId(cid);
        biddingDocument.setCode(genCode(command.getType()));
        BiddingDocument result = repository.save(biddingDocument);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                BiddingDocument.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(result).getMap());
        workflowService.startRequest(RequestContext.of(cid, uid), result.getId(), entityName, entityName, result.getBiddingDocumentName(), variables);
        biddingDocument.setState(Constants.NEW);
        //----------------------

        for (BiddingDocumentPartDto i : command.getBiddingDocumentPartDto()) {
            BiddingDocumentPart biddingDocumentPart;
            biddingDocumentPart = MapperUtils.map(i, BiddingDocumentPart.class);
            biddingDocumentPart.setBiddingDocumentId(result.getId());
            list.add(biddingDocumentPart);
        }

        biddingDocumentPartRepository.saveAll(list);

//        update state of evaluation form
//        evaluationFormService.changeState(cid, uid, command.getBiddingCode(), EvaluationFormStateEnum.UNCONFIRMED.getValue());
//
//
//        // Check list
//        CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
//                .type(CheckListTypeEnum.CHECK_LIST_TYPE_100.getValue())
//                .refType(BiddingDocument.class.getSimpleName())
//                .refId(biddingDocument.getBiddingCode())
//                .state(ObjectAssignStateEnum.COMPLETED.getValue())
//                .userId(biddingDocument.getCreateBy())
//                .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
//                .build();
//
//        CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
//                .biddingPackageCode(biddingDocument.getBiddingCode())
//                .type(CheckListTypeEnum.CHECK_LIST_TYPE_110.getValue())
//                .refType(BiddingDocument.class.getSimpleName())
//                .refId(biddingDocument.getBiddingCode())
//                .payload(CheckListPayloadDto.builder()
//                        .type(BiddingPackage.class.getSimpleName())
//                        .code(biddingDocument.getBiddingCode())
//                        .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, biddingDocument.getBiddingCode()))
//                        .build()
//                )
//                .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
//                .masterUid(biddingDocument.getCreateBy())
//                .title("Trình ký KH LCNT, HSMT/HSYC, Thẩm định dự toán (nếu có)")
//                .involve(List.of(biddingDocument.getCreateBy()))
//                .build();
//
//        CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
//                .completeCommand(completeCheckListDto)
//                .createCommand(createCheckListDto)
//                .build();
//
//        applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, cid, 0, null, checkListCompleteAndCreateCommand));
//        evaluationFormV2Service.createForm(cid, uid, result.getId(), command.getEvaluationForm(),null);

        return biddingDocument;
    }

    @Transactional
    public BiddingDocument updateBiddingDocument(Long cid, String uid, Long id, BiddingDocumentUpdateCommand command) {
        validateEvaluationForm(command.getEvaluationForm());
        Optional<BiddingDocument> biddingDocumentOptional = repository.findByIdAndStateIn(id,
                Set.of(Constants.NEW_BIDDING_DOCUMENT,
                        Constants.REJECT_BIDDING_DOCUMENT, Constants.RETRIEVE_BIDDING_DOCUMENT, Constants.ADJUST_BIDDING_DOCUMENT));

        if (biddingDocumentOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_document_is_existed);
        }

        List<BiddingDocumentPart> biddingDocumentParts = biddingDocumentPartRepository.findByBiddingDocumentId(id);

        BiddingDocument biddingDocument = biddingDocumentOptional.get();

        if (command.getBiddingDocumentName() != null) {
            biddingDocument.setBiddingDocumentName(command.getBiddingDocumentName());
        }

//        biddingDocument.setEffectiveBiddingDocumentTime(command.getEffectiveBiddingDocumentTime());
//        biddingDocument.setEffectiveBiddingDocumentUnit(command.getEffectiveBiddingDocumentUnit());
//        biddingDocument.setWarrantyTime(command.getWarrantyTime());
//        biddingDocument.setWarrantyUnit(command.getWarrantyUnit());
//        biddingDocument.setServiceLocation(command.getServiceLocation());
//        biddingDocument.setBidCoverValue(command.getBidCoverValue());
//        biddingDocument.setBidEffectiveCoverTime(command.getBidEffectiveCoverTime());
//        biddingDocument.setBidEffectiveCoverUnit(command.getBidEffectiveCoverUnit());
//        biddingDocument.setConductSurvey(command.getConductSurvey());
//        biddingDocument.setAlternativeTechnicalPlan(command.getAlternativeTechnicalPlan());
//        biddingDocument.setSpecialSubvendor(command.getSpecialSubvendor());
//        biddingDocument.setRangeWorkingForSubvendor(command.getRangeWorkingForSubvendor());
//        biddingDocument.setOtherSourceFund(command.getOtherSourceFund());
//        biddingDocument.setUpdateBy(uid);

        // cho phần mời chào giá
//        biddingDocument.setCurrencyCode(command.getCurrencyCode());
//        biddingDocument.setNotes(command.getNotes());
//        biddingDocument.setPayExpire(command.getPayExpire());
//        biddingDocument.setSubmitExpire(command.getSubmitExpire());
//        biddingDocument.setReceiveLocal(command.getReceiveLocal());
//        biddingDocument.setContact(command.getContact());
//        biddingDocument.setRequireContent(command.getRequireContent());
//        biddingDocument.setHandoverTime(command.getHandoverTime());

        for (BiddingDocumentPartDto i : command.getBiddingDocumentPartDto()) {
            for (BiddingDocumentPart j : biddingDocumentParts) {
                if (i.getNumber().equals(j.getNumber())) {
                    j.setCoverUnit(i.getCoverUnit());
                    j.setCoverValue(i.getCoverValue());
                }
            }
        }

        repository.save(biddingDocument);
        biddingDocumentPartRepository.saveAll(biddingDocumentParts);

        //Tìm bộ tiêu chí theo hồ sơ thầu
//        EvaluationFormV2 formByBiddingDocument = evaluationFormV2Service.getEvaluationFormByRefId(cid, biddingDocument.getId());
        // Nếu khác  bộ tiêu chí ban đầu
//        if (command.getEvaluationForm().getId() == null || !command.getEvaluationForm().getId().equals(formByBiddingDocument.getId()) || command.getEvaluationForm().getIsEdit()) {
        evaluationFormV2Service.deleteForm(cid, biddingDocument.getId());
//        evaluationFormV2Service.createForm(cid, uid, biddingDocument.getId(), command.getEvaluationForm(),null);
//        }
        return biddingDocument;
    }

    @Transactional(readOnly = true)
    public Page filterBiddingDocument(Long cid, String uid, FilterBiddingDocumentDto filter, String letter, Pageable pageable) {

        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");

        Instant now = Instant.now();

        Instant start;
        Instant end;

        try {

            start = filter.getStart() == null
                    ? LocalDate.of(1980, 12, 12)
                    .atStartOfDay(zoneId)
                    .toInstant()
                    : filter.getStart()
                    .atZone(zoneId)
                    .toLocalDate()
                    .atStartOfDay(zoneId)
                    .toInstant();

            end = filter.getEnd() == null
                    ? LocalDate.of(4000, 12, 12)
                    .atStartOfDay(zoneId)
                    .toInstant()
                    : filter.getEnd()
                    .atZone(zoneId)
                    .toLocalDate()
                    .plusDays(1)
                    .atStartOfDay(zoneId)
                    .toInstant();

        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage());
        }

        PermissionResultDto perm = permissionService.checkPermission(cid, uid, BiddingDocument.class.getSimpleName());

        Page<BiddingDocument> list = repository.filterAndFind(
                cid, letter, start, end,
                !filter.getBiddingIds().isEmpty() ? filter.getBiddingIds() : null,
                filter.getTypeDocument() != null ? filter.getTypeDocument() : null,
                !filter.getCreateBy().isEmpty() ? filter.getCreateBy() : null,
                !filter.getState().isEmpty() ? filter.getState() : null,
                !filter.getBiddingType().isEmpty() ? filter.getBiddingType() : null,
                !filter.getBiddingMethod().isEmpty() ? filter.getBiddingMethod() : null,
                com.xdp.utils.ShoppingSectorFilter.OFF.flag(), com.xdp.utils.ShoppingSectorFilter.OFF.ids(),
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                perm.getBiddingPackages(),
                pageable
        );
        List<BiddingDocumentListDto> result = new ArrayList<>();
        List<String> biddingCode = new ArrayList<>();
        Set<Long> ids = new HashSet<>();

        for (int i = 0; i < list.getNumberOfElements(); i++) {
            BiddingDocumentListDto item = MapperUtils.map(list.getContent().get(i), BiddingDocumentListDto.class);
            item.setHaveTeam(false);
            result.add(item);
            if (item.getBiddingCode() != null) {
                biddingCode.add(item.getBiddingCode());
            }
            ids.add(item.getId());
        }

        Map<String, Boolean> listCheck = policyAndDeployService.getPolicyAndDeployInBiddingIds(biddingCode);
        Set<String> ppState = Set.of("NEW", "REJECT", "PENDING", "APPROVED", "ADJUST", "RETRIEVE");
        List<AppraisalBiddingDocument> mapping = appraisalBiddingDocumentRepository.findAllByBiddingDocumentIdInAndPpStateIn(ids, ppState);

        for (int i = 0; i < result.size(); i++) {
            for (int j = 0; j < mapping.size(); j++) {
                if (mapping.get(j).getBiddingDocumentId().equals(result.get(i).getId())) {
                    result.get(i).setAppraisalBiddingDocumentId(mapping.get(j).getId());
                    result.get(i).setStateAppraisalBiddingDocument(mapping.get(j).getPpState());
                }
            }
            // check xem có tổ k

            if (listCheck.containsKey(result.get(i).getBiddingCode())) {
                result.get(i).setHaveTeam(listCheck.get(result.get(i).getBiddingCode()));
            }
        }

        return new PageImpl(result, pageable, list.getTotalElements());
    }

    public BiddingDocumentDto getOneBiddingDocument(Long cid, String uid, Long id) {
        BiddingDocumentDto result;
        List<BiddingDocumentPartDto> resultPart = new ArrayList<>();

        Optional<BiddingDocument> biddingDocumentOptional = repository.findById(id);

        if (biddingDocumentOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_document_is_not_existed);
        }

        List<BiddingDocumentPart> biddingDocumentPartOptional = biddingDocumentPartRepository.findByBiddingDocumentId(id);

        result = MapperUtils.map(biddingDocumentOptional.get(), BiddingDocumentDto.class);
        for (BiddingDocumentPart i : biddingDocumentPartOptional) {
            resultPart.add(MapperUtils.map(i, BiddingDocumentPartDto.class));
        }

        // lấy bộ tiêu chí gắn với hồ sơ
//        EvaluationFormV2 evaluationFormV2 = evaluationFormV2Service.getEvaluationFormByRefId(cid, biddingDocumentOptional.get().getId());
//        EvaluationFormV2Command cmd = evaluationFormV2Service.getDetailByEvaluationFormV2Id(cid, evaluationFormV2.getId());
//        result.setBiddingDocumentPartDto(resultPart);
//        result.setEvaluationForm(cmd);
        return result;
    }

    public BiddingDocumentDto getOneBiddingDocumentByBiddingCode(Long cid, String uid, String biddingCode) {
        BiddingDocumentDto result;
        List<BiddingDocumentPartDto> resultPart = new ArrayList<>();

        Optional<BiddingDocument> biddingDocumentOptional = repository.findByBiddingCodeAndStateInAndStatus(biddingCode,
                Set.of(Constants.NEW_BIDDING_DOCUMENT, Constants.PENDING_BIDDING_DOCUMENT, Constants.APPROVED_BIDDING_DOCUMENT,
                        Constants.REJECT_BIDDING_DOCUMENT, Constants.RETRIEVE_BIDDING_DOCUMENT, Constants.ADJUST_BIDDING_DOCUMENT), Constants.ENTITY_ACTIVE);

        if (biddingDocumentOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_document_is_not_existed);
        }

        List<BiddingDocumentPart> biddingDocumentPartOptional = biddingDocumentPartRepository.findByBiddingDocumentId(biddingDocumentOptional.get().getId());

        result = MapperUtils.map(biddingDocumentOptional.get(), BiddingDocumentDto.class);
        for (BiddingDocumentPart i : biddingDocumentPartOptional) {
            resultPart.add(MapperUtils.map(i, BiddingDocumentPartDto.class));
        }

        result.setBiddingDocumentPartDto(resultPart);
        return result;
    }

    public BiddingDocument updateOpenCloseBiddingDate(String biddingCode, String type, Instant closedBiddingDate, Instant openedBiddingDate,
                                                      Instant biddingDocumentPublish, Instant portalOnPublishDate) {

        Optional<BiddingDocument> biddingDocumentOptional = repository.findByBiddingCodeAndStateNotIn(biddingCode, Set.of("CANCELED_EOFFICE"));
        if (biddingDocumentOptional.isEmpty()) {
            return new BiddingDocument();
        }

        BiddingDocument biddingDocument = biddingDocumentOptional.get();
        List<String> listTenderNotice = List.of("DOMESTIC_OPEN_BIDDING", "INTERNATIONAL_OPEN_BIDDING", "DOMESTIC_NORMAL_COMPETITIVE_OFFER", "REGULAR_FOREIGN_COMPETITIVE_OFFER", "COMPARE_COMPETITIVE_QUOTE_MACHINE");
        List<String> listTenderInvitation = List.of("DOMESTIC_LIMITED_BIDDING", "APPOINTING_DOMESTIC_CONTRACTOR", "INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER", "DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER", "INTERNATIONAL_LIMITED_BIDDING");

//        if (listTenderNotice.contains(biddingDocument.getBiddingType()) && Objects.equals(type, Constants.TENDER_NOTICE)) {
//            repository.updateOpenCloseBiddingDate(biddingCode, closedBiddingDate, openedBiddingDate);
//            biddingPackageService.updateOpenAndCloseTime(biddingDocument.getCompanyId(), biddingCode, closedBiddingDate,
//                    openedBiddingDate, BiddingPackageEnum.INVITATION_BIDDING.getValue(), biddingDocumentPublish,
//                    portalOnPublishDate);
//
//        } else if (listTenderInvitation.contains(biddingDocument.getBiddingType()) && Objects.equals(type, Constants.TENDER_INVITATION_LETTER)) {
//            repository.updateOpenCloseBiddingDate(biddingCode, closedBiddingDate, openedBiddingDate);
//            biddingPackageService.updateOpenAndCloseTime(biddingDocument.getCompanyId(), biddingCode, closedBiddingDate,
//                    openedBiddingDate, BiddingPackageEnum.INVITATION_BIDDING.getValue(), biddingDocumentPublish,
//                    portalOnPublishDate);
//        } else new BiddingDocument();
        return biddingDocument;
    }

    @Transactional
    public BiddingDocumentDto changeStateBiddingDocument(Long cid, String uid, Long id, String state) {
        BiddingDocumentDto result = new BiddingDocumentDto();
        Optional<BiddingDocument> checkEbidding = repository.findByIdAndStateIn(id,
                Set.of(Constants.NEW_BIDDING_DOCUMENT, Constants.PENDING_BIDDING_DOCUMENT, Constants.APPROVED_BIDDING_DOCUMENT,
                        Constants.REJECT_BIDDING_DOCUMENT, Constants.RETRIEVE_BIDDING_DOCUMENT, Constants.ADJUST_BIDDING_DOCUMENT,
                        Constants.CONFIRMED_BIDDING_DOCUMENT));
        if (checkEbidding.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_document_is_not_existed);
        }
        BiddingDocument bidding = checkEbidding.get();

        boolean states = stateService.checkNextState(Constants.BIDDING_DOCUMENT, Constants.BIDDING_DOCUMENT, state, bidding.getState());
        if (states) {
            //update state of evaluation form
            String stateOfEvaluationForm = null;
            if (Constants.PENDING_BIDDING_DOCUMENT.equals(state)) {
                stateOfEvaluationForm = EvaluationFormStateEnum.PENDING.getValue();
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_110.getValue())
                        .refType(BiddingDocument.class.getSimpleName())
                        .refId(bidding.getBiddingCode())
                        .state(ObjectAssignStateEnum.IN_PROGRESS.getValue())
                        .userId(bidding.getCreateBy())
                        .hardComplete(Constants.FORCE_UPDATE)
                        .build();
                applicationEventPublisher.publishEvent(new AsyncUpdateCheckListEvent(this, cid, 0, null, completeCheckListDto));
            } else if (List.of(Constants.REJECT_BIDDING_DOCUMENT, Constants.RETRIEVE_BIDDING_DOCUMENT).contains(state)) {
                stateOfEvaluationForm = EvaluationFormStateEnum.UNCONFIRMED.getValue();
            } else if (List.of(Constants.CONFIRMED_BIDDING_DOCUMENT, Constants.CONFIRMED_BIDDING_DOCUMENT).contains(state)) {
                stateOfEvaluationForm = EvaluationFormStateEnum.CONFIRMED.getValue();
            } else if (List.of(Constants.CANCELED_BIDDING_DOCUMENT, Constants.CANCELED_BIDDING_DOCUMENT).contains(state)) {
                stateOfEvaluationForm = EvaluationFormStateEnum.CANCELED.getValue();
            } else if (Constants.APPROVED.equals(state)) {
                stateOfEvaluationForm = EvaluationFormStateEnum.CONFIRMED.getValue();
            } else if (Constants.CANCELED_EOFFICE.equals(state)) {
                stateOfEvaluationForm = EvaluationFormStateEnum.CANCELED.getValue();
            }
            evaluationFormService.changeState(cid, uid, bidding.getBiddingCode(), stateOfEvaluationForm);

//            update some milestone in bidding package
            if (Constants.APPROVED.equals(state)) {
//                biddingPackageService.updateTimesRelateBiddingDocument(cid,
//                        bidding.getBiddingCode(),
//                        bidding.getEffectiveBiddingDocumentTime(),
//                        bidding.getEffectiveBiddingDocumentUnit(),
//                        bidding.getBidEffectiveCoverTime(),
//                        bidding.getBidEffectiveCoverUnit());

                // Trình ký KH LCNT, HSMT/HSYC, Thẩm định dự toán (nếu có)

                // Check list
                CheckListCompleteCommand completeCheckListDto = CheckListCompleteCommand.builder()
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_110.getValue())
                        .refType(BiddingDocument.class.getSimpleName())
                        .refId(bidding.getBiddingCode())
                        .state(ObjectAssignStateEnum.COMPLETED.getValue())
                        .userId(bidding.getCreateBy())
                        .hardComplete(com.xdp.utils.constant.Constants.FORCE_UPDATE)
                        .build();

                CheckListCreateCommand createCheckListDto = CheckListCreateCommand.builder()
                        .biddingPackageCode(bidding.getBiddingCode())
                        .type(CheckListTypeEnum.CHECK_LIST_TYPE_120.getValue())
                        .refType(TenderNotice.class.getSimpleName())
                        .refId(bidding.getBiddingCode())
                        .payload(CheckListPayloadDto.builder()
                                .type(BiddingPackage.class.getSimpleName())
                                .code(bidding.getBiddingCode())
                                .name(StaticContextAccessor.getBean(BiddingPackageService.class).getBiddingPackageNameByCode(cid, bidding.getBiddingCode()))
                                .build()
                        )
                        .requireDone(com.xdp.utils.constant.Constants.REQUIRE_ALL)
                        .masterUid(bidding.getCreateBy())
                        .title("Tạo Thông báo mời thầu")
                        .involve(List.of(bidding.getCreateBy()))
                        .build();

                CheckListCompleteAndCreateCommand checkListCompleteAndCreateCommand = CheckListCompleteAndCreateCommand.builder()
                        .completeCommand(completeCheckListDto)
                        .createCommand(createCheckListDto)
                        .build();

                applicationEventPublisher.publishEvent(new AsyncCompleteAndCreateCheckListEvent(this, cid, 0, null, checkListCompleteAndCreateCommand));
            }
            bidding.setState(state);
        } else {
            throw new BusinessException(BusinessCode.bidding_document_cannot_change_state);
        }
        repository.save(bidding);

        List<BiddingDocumentPartDto> resultPart = new ArrayList<>();
        Optional<BiddingDocument> biddingDocumentOptional = repository.findById(id);
        if (biddingDocumentOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_document_is_not_existed);
        }
        List<BiddingDocumentPart> biddingDocumentPartOptional = biddingDocumentPartRepository.findByBiddingDocumentId(id);

        result = MapperUtils.map(biddingDocumentOptional.get(), BiddingDocumentDto.class);
        for (BiddingDocumentPart i : biddingDocumentPartOptional) {
            resultPart.add(MapperUtils.map(i, BiddingDocumentPartDto.class));
        }

        result.setBiddingDocumentPartDto(resultPart);
        return result;
    }

    private String genCode(String type) {
        List<BiddingDocument> check = repository.findByType(type);

        if (check.size() == 0) {
            return type + "_000001";
        }
        String count[] = check.get(0).getCode().split("_");
        Integer number = Integer.valueOf(count[1]);

        int dem = 6;
        String format = "%0" + dem + "d";

        return String.format("%s_%s", type, String.format(format, Integer.parseInt(count[1]) + 1));
    }

    public void handleEOffice(Long companyId, Long id, EOStateEnum state, String reason) {
        // nothing
        BiddingDocument biddingDocument = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        String nexState = null;
        if (state == EOStateEnum.APPROVED) {
            nexState = Constants.APPROVED;

        } else if (state == EOStateEnum.REJECTED) {
            nexState = Constants.CANCELED_EOFFICE;

        } else if (state == EOStateEnum.CANCELED) {
            nexState = Constants.CANCELED_EOFFICE;

        } else if (state == EOStateEnum.SIGNING) {
            nexState = Constants.PENDING;

        } else if (state == EOStateEnum.RETURNED) {
            nexState = Constants.REJECT;

        } else if (state == EOStateEnum.DRAFT) {
            nexState = Constants.RETRIEVE;

        } else {
            // nexState = null;
        }
        if (nexState != null) {
            changeStateBiddingDocument(companyId, "system", biddingDocument.getId(), nexState);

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

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("rootId") == null) {
            throw new BusinessException("RootId không tồn tại");
        }
        var pr = repository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("rootId").toString())).orElse(new BiddingDocument());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setState(stage);
//        pr.setBdState(stage);
        repository.save(pr);
    }
}
