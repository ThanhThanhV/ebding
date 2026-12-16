package com.xdp.service;

import com.xdp.command.BidDocumentDto;
import com.xdp.command.EvaluationFormV2Command;
import com.xdp.command.SingleEventSentByTemplateCommand;
import com.xdp.dto.*;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.*;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.Constants.*;


@Service
@Slf4j
public class BiddingDocumentV2Service extends BaseService<BiddingDocument, Long, BiddingDocumentRepository> {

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
    private final EventService eventService;
    private final BiddingPackageItemRepository biddingPackageItemRepository;
    private final BiddingPackageVendorService biddingPackageVendorService;
    @org.springframework.beans.factory.annotation.Autowired
    private SupplierQuotationRepository supplierQuotationRepository;
    @org.springframework.beans.factory.annotation.Autowired
    private SupplierQuotationItemRepository supplierQuotationItemRepository;
    /** Lazy: PriceBankSyncService → BiddingEvaluationService → BiddingDocumentV2Service (vòng phụ thuộc). */
    @org.springframework.beans.factory.annotation.Autowired
    @org.springframework.context.annotation.Lazy
    private PriceBankSyncService priceBankSyncService;

    public BiddingDocumentV2Service(BiddingDocumentRepository repository, BiddingDocumentPartRepository biddingDocumentPartRepository, EvaluationFormRepository evaluationFormRepository, VendorSelectionPlanRepository vendorSelectionPlanRepository, AppraisalBiddingDocumentRepository appraisalBiddingDocumentRepository, PolicyAndDeployService policyAndDeployService, StateService stateService, BiddingPackageService biddingPackageService, EvaluationFormService evaluationFormService, PermissionService permissionService, ApplicationEventPublisher applicationEventPublisher, WorkflowService workflowService, DataProcessAutoCallRepo dataProcessAutoCallRepo, PolicyDeployAndVendorRepository policyDeployAndVendorRepository, EvaluationFormV2Service evaluationFormV2Service, EventService eventService, BiddingPackageItemRepository biddingPackageItemRepository, BiddingPackageVendorService biddingPackageVendorService) {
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
        this.eventService = eventService;
        this.biddingPackageItemRepository = biddingPackageItemRepository;
        this.biddingPackageVendorService = biddingPackageVendorService;
    }

    public void validateEvaluationForm(EvaluationFormV2Command evaluationForm) throws BusinessException {
        if (evaluationForm == null) {
            throw new BusinessException(BusinessCode.evaluation_form_not_null);
        }
    }

    protected void validate(Long cid, BidDocumentDto command) {
        if (command.getBiddingId() == null || command.getBiddingCode() == null) {
            throw new BusinessException(BusinessCode.bidding_package_not_found.getMsg());
        }
        BiddingPackageDto biddingPackage = biddingPackageService.findOne(cid, command.getBiddingCode());
        if (biddingPackage == null) {
            throw new BusinessException(BusinessCode.bidding_package_not_found.getMsg());
        }
        List<String> hsmtBiddingTypes = List.of(
            "DOMESTIC_OPEN_BIDDING", "INTERNATIONAL_OPEN_BIDDING",
            "DOMESTIC_NORMAL_COMPETITIVE_OFFER", "REGULAR_FOREIGN_COMPETITIVE_OFFER",
            "COMPARE_COMPETITIVE_QUOTE_MACHINE", "DOMESTIC_LIMITED_BIDDING", "INTERNATIONAL_LIMITED_BIDDING"
        );
        if (hsmtBiddingTypes.contains(biddingPackage.getBiddingType())
                && !biddingPackage.getState().equals(BidPackageStateEnum.RFP_DOCUMENT.getCode())) {
            throw new BusinessException(BusinessCode.bidding_package_state_invalid.getMsg());
        }
        List<String> nonHsmtTypes = List.of("DIRECT_PURCHASE", "COMPETITIVE_OFFER");
        String resolvedBiddingType = command.getBiddingType() != null ? command.getBiddingType() : biddingPackage.getBiddingType();
        if (!nonHsmtTypes.contains(resolvedBiddingType)) {
            if (command.getEffectivePeriod() == null || command.getEffectivePeriod() <= 0) {
                throw new BusinessException(BusinessCode.invalid_input);
            }
            if (command.getHasSubSpecialVendor() == null) {
                throw new BusinessException(BusinessCode.invalid_input);
            }
            if (command.getIsAltTechMethod() == null) {
                throw new BusinessException(BusinessCode.invalid_input);
            }
            if (command.getContractType() == null) {
                throw new BusinessException(BusinessCode.invalid_input);
            }
        }
    }

    @Transactional
    public BiddingDocument createBiddingDocument(Long cid, String uid, BidDocumentDto command) {
        validate(cid, command);

        String biddingType = command.getBiddingType() != null ? command.getBiddingType()
                : biddingPackageService.findOne(cid, command.getBiddingCode()).getBiddingType();
        if ("DIRECT_PURCHASE".equals(biddingType)) {
            // Mua sắm trực tiếp không qua KHLCNT: gói phải có ít nhất 1 báo giá NCC đã phê duyệt
            boolean hasApprovedQuotation = !supplierQuotationRepository
                    .findAllByCompanyIdAndBiddingPackageCodeAndStateAndStatus(cid, command.getBiddingCode(), "APPROVED",
                            com.xdp.lib.utils.Constants.ENTITY_ACTIVE)
                    .isEmpty();
            if (!hasApprovedQuotation) {
                throw new BusinessException("Gói mua sắm " + command.getBiddingCode() + " chưa có báo giá nhà cung cấp được phê duyệt");
            }
        } else {
            boolean isExistsVendor = vendorSelectionPlanRepository.existsByCompanyIdAndBiddingPackageCodeAndVspStateAndStatus(
                    cid, command.getBiddingCode(), VspStateEnum.APPROVED.getValue(),
                    com.xdp.lib.utils.Constants.ENTITY_ACTIVE);

            if (!isExistsVendor) {
                throw new BusinessException(BusinessCode.bidding_package_not_have_bidding_method);
            }
        }

        if (repository.existsByCompanyIdAndBiddingCode(cid, command.getBiddingCode())) {
            throw new BusinessException(BusinessCode.bidding_document_is_existed);
        }

        BiddingDocument biddingDocument;

        biddingDocument = MapperUtils.map(command, BiddingDocument.class);
        biddingDocument.setCreateBy(uid);
        biddingDocument.setUpdateBy(uid);
        biddingDocument.setCompanyId(cid);
        biddingDocument.setCode(genCode());
        // NCC chỉ định chỉ được chọn khi hồ sơ đang duyệt (select-quotation), không nhận từ body tạo mới
        biddingDocument.setSelectedQuotationId(null);
        BiddingDocument result = repository.save(biddingDocument);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                BiddingDocument.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(result).getMap());
        workflowService.startRequest(RequestContext.of(cid, uid),result.getId(), entityName, entityName, result.getBiddingCode(), variables);
        List<BiddingDocumentPart> list = new ArrayList<>();
        if (command.getBiddingDocumentPartDto() != null) {
            for (BiddingDocumentPartDto i : command.getBiddingDocumentPartDto()) {
                BiddingDocumentPart biddingDocumentPart;
                biddingDocumentPart = MapperUtils.map(i, BiddingDocumentPart.class);
                biddingDocumentPart.setBiddingDocumentId(result.getId());
                list.add(biddingDocumentPart);
            }
        }

        biddingDocumentPartRepository.saveAll(list);
        if (command.getFinancialEvaluationForm() != null && command.getFinancialEvaluationForm().getType() != null) {
            evaluationFormV2Service.createForm(cid, uid, result.getId(), command.getFinancialEvaluationForm(), EvaluationCriteriaType.FINANCIAL);
        }
        if (command.getTechnicalEvaluationForm() != null && command.getTechnicalEvaluationForm().getType() != null) {
            evaluationFormV2Service.createForm(cid, uid, result.getId(), command.getTechnicalEvaluationForm(), EvaluationCriteriaType.TECHNICAL);
        }
        return biddingDocument;
    }

    @Transactional
    public BiddingDocument updateBiddingDocument(Long cid, String uid, Long id, BidDocumentDto command) {
        Optional<BiddingDocument> biddingDocumentOptional = repository.findById(id);
        if (biddingDocumentOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.not_found);
        }
        if (!biddingDocumentOptional.get().getState().equals(Constants.INIT)) {
            throw new BusinessException(BusinessCode.process_approve);
        }

        List<BiddingDocumentPart> biddingDocumentParts = biddingDocumentPartRepository.findByBiddingDocumentId(id);
        BiddingDocument biddingDocument = biddingDocumentOptional.get();
        biddingDocument.setBiddingType(biddingDocument.getBiddingType());
        biddingDocument.setBiddingMethod(biddingDocument.getBiddingMethod());
//        biddingDocument.setBiddingPackageName(biddingDocument.getBiddingPackageName());
        biddingDocument.setBiddingId(biddingDocument.getBiddingId());
        biddingDocument.setBiddingCode(biddingDocument.getBiddingCode());
        biddingDocument.setConductSurvey(biddingDocument.getConductSurvey());
        if (command.getBiddingDocumentName() != null) {
            biddingDocument.setBiddingDocumentName(command.getBiddingDocumentName());
        }
        biddingDocument.setDocumentReleaseDate(command.getDocumentReleaseDate());
        biddingDocument.setBidClosingTime(command.getBidClosingTime());
        biddingDocument.setBidOpeningTime(command.getBidOpeningTime());
        biddingDocument.setBidSecurityAmount(command.getBidSecurityAmount());
        biddingDocument.setPackageValue(command.getPackageValue());
        biddingDocument.setBidSecurityValidity(command.getBidSecurityValidity());
        biddingDocument.setTechnicalScore(command.getTechnicalScore());
        biddingDocument.setScale(command.getScale());
        biddingDocument.setEvaluationMethod(command.getEvaluationMethod());
        biddingDocument.setContractType(biddingDocument.getContractType());
        biddingDocument.setContractValidity(biddingDocument.getContractValidity());
        biddingDocument.setContractValidityUnit(biddingDocument.getContractValidityUnit());
        biddingDocument.setDeliveryLocation(command.getDeliveryLocation());
        biddingDocument.setDeliveryTime(command.getDeliveryTime());
        biddingDocument.setWarrantyTime(command.getWarrantyTime());
        biddingDocument.setWarrantyUnit(command.getWarrantyUnit());
        biddingDocument.setNoticeTemplate(command.getNoticeTemplate());
        biddingDocument.setNoticeTitle(command.getNoticeTitle());
        biddingDocument.setNoticeContent(command.getNoticeContent());
        biddingDocument.setEffectivePeriod(command.getEffectivePeriod());
        biddingDocument.setHasSubSpecialVendor(command.getHasSubSpecialVendor());
        biddingDocument.setIsAltTechMethod(command.getIsAltTechMethod());
        biddingDocument.setFundCode(command.getFundCode());
        biddingDocument.setScopeOfWorkHasSubVendor(command.getScopeOfWorkHasSubVendor());
        biddingDocument.setDurationOfContract(command.getDurationOfContract());
        biddingDocument.setEvaluateTime(command.getEvaluateTime());
        biddingDocument.setExpectedReleaseTime(command.getExpectedReleaseTime());
        biddingDocument.setExpectedExpireTime(command.getExpectedExpireTime());
        biddingDocument.setExpectedApproveTime(command.getExpectedApproveTime());
        biddingDocument.setExpectedContractTime(command.getExpectedContractTime());
        biddingDocument.setEstimateStartTime(command.getEstimateStartTime());
        biddingDocument.setPartNumber(command.getPartNumber());
        biddingDocument.setSelectedVendor(command.getSelectedVendor());
        biddingDocument.setSelectionReason(command.getSelectionReason());

        if (command.getBiddingDocumentPartDto() != null) {
            for (BiddingDocumentPartDto i : command.getBiddingDocumentPartDto()) {
                for (BiddingDocumentPart j : biddingDocumentParts) {
                    if (i.getNumber().equals(j.getNumber())) {
                        j.setCoverUnit(i.getCoverUnit());
                        j.setCoverValue(i.getCoverValue());
                    }
                }
            }
        }

        repository.save(biddingDocument);
        biddingDocumentPartRepository.saveAll(biddingDocumentParts);

        //Tìm bộ tiêu chí theo hồ sơ thầu
//        EvaluationFormV2 formByBiddingDocument = evaluationFormV2Service.getEvaluationFormByRefId(cid, biddingDocument.getId());
        // Nếu khác  bộ tiêu chí ban đầu
//        if (command.getEvaluationForm().getId() == null || !command.getEvaluationForm().getId().equals(formByBiddingDocument.getId()) || command.getEvaluationForm().getIsEdit()) {
        boolean hasFinancial = command.getFinancialEvaluationForm() != null && command.getFinancialEvaluationForm().getType() != null;
        boolean hasTechnical = command.getTechnicalEvaluationForm() != null && command.getTechnicalEvaluationForm().getType() != null;
        if (hasFinancial || hasTechnical) {
            evaluationFormV2Service.deleteForm(cid, biddingDocument.getId());
            if (hasFinancial) {
                evaluationFormV2Service.createForm(cid, uid, biddingDocument.getId(), command.getFinancialEvaluationForm(), EvaluationCriteriaType.FINANCIAL);
            }
            if (hasTechnical) {
                evaluationFormV2Service.createForm(cid, uid, biddingDocument.getId(), command.getTechnicalEvaluationForm(), EvaluationCriteriaType.TECHNICAL);
            }
        }
        return biddingDocument;
    }

    /**
     * Hồ sơ chào giá chỉ định (mua sắm trực tiếp): chỉ định NCC trong lúc hồ sơ ĐANG DUYỆT (PENDING).
     * Lưu báo giá được chọn (selectedQuotationId) + mã NCC (selectedVendor) — đây là NCC mời chào giá và danh sách
     * HHDV chính thức của hồ sơ; nút Tạo hợp đồng / Tạo PO ở hồ sơ đã duyệt dùng báo giá này.
     */
    // KHÔNG @Transactional: getOneBiddingDocument gọi EvaluationFormV2Service (@Transactional cấp class) — hồ sơ chào giá
    // chỉ định không có bộ tiêu chí nên nó ném evaluation_form_not_exist (đã catch) nhưng vẫn đánh dấu transaction bao ngoài
    // rollback-only → "Transaction silently rolled back..." và mất luôn lựa chọn NCC. repository.save tự có transaction riêng.
    public BidDocumentDto selectQuotation(Long cid, String uid, Long id, Long quotationId) {
        BiddingDocument doc = repository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, id)
                .orElseThrow(() -> new BusinessException(BusinessCode.bidding_document_is_not_existed));
        if (!Constants.PENDING.equals(doc.getState())) {
            throw new BusinessException("Chỉ chọn nhà cung cấp được chỉ định khi hồ sơ đang trong quá trình duyệt");
        }
        if (quotationId == null) {
            throw new BusinessException("Chưa chọn báo giá nhà cung cấp");
        }
        SupplierQuotation quotation = supplierQuotationRepository.findByIdAndCompanyId(quotationId, cid)
                .orElseThrow(() -> new BusinessException("Không tìm thấy báo giá id: " + quotationId));
        if (!Objects.equals(quotation.getStatus(), Constants.ENTITY_ACTIVE) || !"APPROVED".equals(quotation.getState())) {
            throw new BusinessException("Báo giá " + quotation.getQuotationCode() + " chưa được phê duyệt");
        }
        if (!Objects.equals(quotation.getBiddingPackageCode(), doc.getBiddingCode())) {
            throw new BusinessException("Báo giá " + quotation.getQuotationCode() + " không thuộc gói mua sắm " + doc.getBiddingCode());
        }
        doc.setSelectedQuotationId(quotation.getId());
        doc.setSelectedVendor(quotation.getVendorCode());
        doc.setUpdateBy(uid);
        repository.save(doc);
        return getOneBiddingDocument(cid, uid, id);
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
        com.xdp.utils.ShoppingSectorFilter sector = com.xdp.utils.ShoppingSectorFilter.of(filter.getShoppingSectorIds());

        Page<BiddingDocument> list = repository.filterAndFind(
                cid, letter, start, end,
                !filter.getBiddingIds().isEmpty() ? filter.getBiddingIds() : null,
                filter.getTypeDocument() != null ? filter.getTypeDocument() : null,
                !filter.getCreateBy().isEmpty() ? filter.getCreateBy() : null,
                !filter.getState().isEmpty() ? filter.getState() : null,
                !filter.getBiddingType().isEmpty() ? filter.getBiddingType() : null,
                !filter.getBiddingMethod().isEmpty() ? filter.getBiddingMethod() : null,
                sector.flag(), sector.ids(),
                perm.getFull(), perm.getAllowItems(), perm.getGroups(), perm.getFollow(), perm.getOrg(),
                perm.getBiddingPackages(),
                pageable
        );
        List<BiddingDocumentListDto> result = new ArrayList<>();
        List<String> biddingCode = new ArrayList<>();
        Set<Long> ids = new HashSet<>();
        List<String> biddingIds = list.stream().map(BiddingDocument::getBiddingId).toList();
        Map<String, String> biddingPackages = biddingPackageService.findByIds(biddingIds).stream().collect(Collectors.toMap(BiddingPackage::getId, BiddingPackage::getState));

        for (int i = 0; i < list.getNumberOfElements(); i++) {
            BiddingDocumentListDto item = MapperUtils.map(list.getContent().get(i), BiddingDocumentListDto.class);
            String bidState = biddingPackages.get(item.getBiddingId());
            item.setBidPackageState(bidState);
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

    public Page<BidDocumentDto> getAllByCompanyId(Long cid, List<String> biddingCode, List<String> userIds,Integer full, int follow, Pageable pageable) {
            return repository.findByCompanyIdOrBiddingCode(cid,userIds, biddingCode,full,follow, pageable)
                    .map(biddingDocument -> MapperUtils.map(biddingDocument, BidDocumentDto.class));
    }

    public Page<BidDocumentDto> getAllByCompanyIdAndBiddingIds(Long cid, List<String> biddingCode, List<String> userIds, Integer full, int follow, List<String> allowedBiddingIds, Pageable pageable) {
        if (allowedBiddingIds == null || allowedBiddingIds.isEmpty()) return Page.empty(pageable);
        return repository.findByCompanyIdOrBiddingCodeAndBiddingIdIn(cid, userIds, biddingCode, full, follow, allowedBiddingIds, pageable)
                .map(biddingDocument -> MapperUtils.map(biddingDocument, BidDocumentDto.class));
    }


    public BidDocumentDto getOneBiddingDocument(Long cid, String uid, Long id) {
        BidDocumentDto result;
        List<BiddingDocumentPartDto> resultPart = new ArrayList<>();

        Optional<BiddingDocument> biddingDocumentOptional = repository.findById(id);

        if (biddingDocumentOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_document_is_not_existed);
        }


        List<BiddingDocumentPart> biddingDocumentPartOptional = biddingDocumentPartRepository.findByBiddingDocumentId(id);

        result = MapperUtils.map(biddingDocumentOptional.get(), BidDocumentDto.class);
        for (BiddingDocumentPart i : biddingDocumentPartOptional) {
            resultPart.add(MapperUtils.map(i, BiddingDocumentPartDto.class));
        }
        result.setBiddingDocumentPartDto(resultPart);

        Optional<AppraisalBiddingDocument> appraisalBiddingDocument = appraisalBiddingDocumentRepository.findFirstByBiddingDocumentId(biddingDocumentOptional.get().getId());
        appraisalBiddingDocument.ifPresent(biddingDocument -> result.setAppraisalBiddingDocumentId(biddingDocument.getId()));

        VendorSelectionPlan vendorSelectionPlan = vendorSelectionPlanRepository.findByCompanyIdAndBiddingPackageCodeAndStatusAndVspStateNot(cid, biddingDocumentOptional.get().getBiddingCode(), ACTIVE_STATUS, CANCELED).orElse(null);
        if (vendorSelectionPlan != null) {
            result.setVendorSelectionId(vendorSelectionPlan.getId());
        }

        // lấy bộ tiêu chí gắn với hồ sơ (không bắt buộc - chào giá chỉ định không có)
        try {
            EvaluationFormV2 evaluationFormV2OfTech = evaluationFormV2Service.getEvaluationFormByRefIdAndType(cid, biddingDocumentOptional.get().getId(), EvaluationCriteriaType.TECHNICAL);
            EvaluationFormV2Command cmdOfTech = evaluationFormV2Service.getDetailByEvaluationFormV2Id(cid, evaluationFormV2OfTech.getId());
            result.setTechnicalEvaluationForm(cmdOfTech);
        } catch (Exception ignored) {}
        try {
            EvaluationFormV2 evaluationFormV2OfFinan = evaluationFormV2Service.getEvaluationFormByRefIdAndType(cid, biddingDocumentOptional.get().getId(), EvaluationCriteriaType.FINANCIAL);
            EvaluationFormV2Command cmdOfFinan = evaluationFormV2Service.getDetailByEvaluationFormV2Id(cid, evaluationFormV2OfFinan.getId());
            result.setFinancialEvaluationForm(cmdOfFinan);
        } catch (Exception ignored) {}
        result.buildConfigWorkflow();
        return result;
    }

    public BidDocumentDto getOneBiddingDocumentByBiddingCode(Long cid, String uid, String biddingCode) {
        BidDocumentDto result;
        List<BiddingDocumentPartDto> resultPart = new ArrayList<>();

        Optional<BiddingDocument> biddingDocumentOptional = repository.findByBiddingCodeAndStatus(biddingCode, Constants.ENTITY_ACTIVE);

        if (biddingDocumentOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.bidding_document_is_not_existed);
        }

        List<BiddingDocumentPart> biddingDocumentPartOptional = biddingDocumentPartRepository.findByBiddingDocumentId(biddingDocumentOptional.get().getId());

        result = MapperUtils.map(biddingDocumentOptional.get(), BidDocumentDto.class);
        for (BiddingDocumentPart i : biddingDocumentPartOptional) {
            resultPart.add(MapperUtils.map(i, BiddingDocumentPartDto.class));
        }

        result.setBiddingDocumentPartDto(resultPart);

        try {
            EvaluationFormV2 tech = evaluationFormV2Service.getEvaluationFormByRefIdAndType(cid, biddingDocumentOptional.get().getId(), EvaluationCriteriaType.TECHNICAL);
            result.setTechnicalEvaluationForm(evaluationFormV2Service.getDetailByEvaluationFormV2Id(cid, tech.getId()));
        } catch (Exception ignored) {}
        try {
            EvaluationFormV2 finan = evaluationFormV2Service.getEvaluationFormByRefIdAndType(cid, biddingDocumentOptional.get().getId(), EvaluationCriteriaType.FINANCIAL);
            result.setFinancialEvaluationForm(evaluationFormV2Service.getDetailByEvaluationFormV2Id(cid, finan.getId()));
        } catch (Exception ignored) {}

        return result;
    }

    private String genCode() {
        int nextNumber = 1;
        BiddingDocument biddingDocument = repository.findFirstByCodeNotNullAndCodeStartingWithOrderByCreateDateDesc("HSMT_");
        if (biddingDocument != null) {
            try {
                String[] count = biddingDocument.getCode().split("_");
                nextNumber = Integer.parseInt(count[1]) + 1;
            } catch (Exception ignored) {}
        }

        String newCode;
        do {
            newCode = String.format("HSMT_%06d", nextNumber);
            nextNumber++;
        } while (repository.existsByCode(newCode) || evaluationFormRepository.existsByBiddingCode(newCode));

        return newCode;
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
        autoSelectVendorForDirectPurchase(cid, req);
        syncStage(cid, uid, Constants.APPROVED, req); // 3 phê duyệt
        // HSCG chỉ định được duyệt ⇒ ngân hàng giá: giá của NCC được chỉ định thành giá chọn thầu (lỗi chỉ ghi log)
        repository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("rootId").toString()))
                .map(BiddingDocument::getSelectedQuotationId)
                .ifPresent(quotationId -> priceBankSyncService.onDirectPurchaseSelectionApproved(cid, quotationId));
    }

    /**
     * Hồ sơ chào giá chỉ định (mua sắm trực tiếp) cần NCC chỉ định trước khi duyệt — Tạo hợp đồng / Tạo PO sau duyệt dựa
     * vào báo giá được chỉ định. Người duyệt chưa chỉ định (select-quotation) ⇒ tự chọn trong các báo giá đã duyệt của gói:
     * chỉ có 1 thì lấy báo giá đó; nhiều thì lấy báo giá tổng tiền thấp nhất (bằng tiền ⇒ bản mới nhất). Gói chưa có báo
     * giá đã duyệt ⇒ chặn duyệt.
     */
    private void autoSelectVendorForDirectPurchase(Long cid, Map<String, Object> req) {
        if (req == null || req.get("rootId") == null) return; // syncStage báo lỗi rootId
        BiddingDocument doc = repository
                .findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("rootId").toString()))
                .orElse(null);
        if (doc == null || !needsSelectedVendor(cid, doc)) return; // không tìm thấy → syncStage báo lỗi như cũ
        SupplierQuotation quotation = pickDefaultQuotation(cid, doc)
                .orElseThrow(() -> new BusinessException(noQuotationReason(doc)));
        doc.setSelectedQuotationId(quotation.getId());
        doc.setSelectedVendor(quotation.getVendorCode());
        repository.save(doc);
        log.info("Hồ sơ chào giá chỉ định {}: chưa chỉ định NCC ⇒ tự chọn báo giá {} của NCC {}",
                doc.getCode(), quotation.getQuotationCode(), quotation.getVendorCode());
    }

    /**
     * Báo giá NCC đã chỉ định ở hồ sơ chào giá ĐÃ DUYỆT mới nhất của gói (mua sắm trực tiếp) — PO chọn gói thì điền NCC
     * và hàng theo báo giá này. Trả {biddingDocumentId, biddingDocumentCode, selectedQuotationId}; chưa có thì null.
     */
    public Map<String, Object> findSelectedQuotation(Long cid, String biddingCode) {
        return repository.findAllByCompanyIdAndBiddingCodeAndStateAndStatus(cid, biddingCode, Constants.APPROVED, Constants.ENTITY_ACTIVE)
                .stream()
                .filter(d -> d.getSelectedQuotationId() != null)
                .max(java.util.Comparator.comparing(d -> d.getModifiedDate() != null ? d.getModifiedDate()
                        : (d.getCreateDate() != null ? d.getCreateDate() : java.time.Instant.EPOCH)))
                .map(d -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("biddingDocumentId", d.getId());
                    m.put("biddingDocumentCode", d.getCode());
                    m.put("selectedQuotationId", d.getSelectedQuotationId());
                    return m;
                })
                .orElse(null);
    }

    /**
     * FE hỏi trước để ẩn/hiện nút phê duyệt — cùng điều kiện với sync-approve ({@link #autoSelectVendorForDirectPurchase}).
     * Trả {canApprove, reason, selectedQuotationId, autoSelectedQuotationId, autoSelectedVendorCode}:
     * canApprove=false khi hồ sơ mua sắm trực tiếp chưa chỉ định NCC và gói chưa có báo giá đã duyệt;
     * autoSelected* = báo giá sẽ được tự chọn khi duyệt (chỉ có khi chưa chỉ định NCC).
     */
    public Map<String, Object> checkCanApprove(Long cid, Long id) {
        BiddingDocument doc = repository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, id)
                .orElseThrow(() -> new BusinessException(BusinessCode.bidding_document_is_not_existed));
        Map<String, Object> result = new HashMap<>();
        result.put("canApprove", true);
        result.put("reason", null);
        result.put("selectedQuotationId", doc.getSelectedQuotationId());
        if (needsSelectedVendor(cid, doc)) {
            Optional<SupplierQuotation> auto = pickDefaultQuotation(cid, doc);
            result.put("canApprove", auto.isPresent());
            result.put("reason", auto.isPresent() ? null : noQuotationReason(doc));
            auto.ifPresent(q -> {
                result.put("autoSelectedQuotationId", q.getId());
                result.put("autoSelectedQuotationCode", q.getQuotationCode());
                result.put("autoSelectedVendorCode", q.getVendorCode());
            });
        }
        return result;
    }

    /** Hồ sơ thuộc gói mua sắm trực tiếp và chưa chỉ định NCC. */
    private boolean needsSelectedVendor(Long cid, BiddingDocument doc) {
        if (doc.getSelectedQuotationId() != null) return false;
        String biddingType = doc.getBiddingType();
        if (biddingType == null && doc.getBiddingCode() != null) {
            try {
                BiddingPackageDto pkg = biddingPackageService.findOne(cid, doc.getBiddingCode());
                biddingType = pkg != null ? pkg.getBiddingType() : null;
            } catch (Exception e) {
                log.warn("requireSelectedVendor: không đọc được gói {}: {}", doc.getBiddingCode(), e.getMessage());
            }
        }
        return "DIRECT_PURCHASE".equals(biddingType);
    }

    /**
     * Báo giá mặc định, xét đúng tập báo giá màn hồ sơ chào giá chỉ định hiển thị (SupplierQuotationService
     * .findApprovedByPackage): báo giá đã duyệt của gói, mỗi NCC chỉ lấy phiên bản mới nhất trong các phiên bản đã duyệt.
     * 1 báo giá ⇒ báo giá đó; nhiều ⇒ báo giá chào được nhiều dòng hàng nhất (có số lượng và giá bán > 0) trước — để báo
     * giá chào thiếu hàng không "rẻ" giả — rồi tổng tiền (Σ số lượng × giá bán) thấp nhất, bằng tiền ⇒ bản mới nhất.
     * Không quy đổi tiền tệ.
     */
    private Optional<SupplierQuotation> pickDefaultQuotation(Long cid, BiddingDocument doc) {
        if (doc.getBiddingCode() == null) return Optional.empty();
        Map<String, SupplierQuotation> latestByVendor = new LinkedHashMap<>();
        supplierQuotationRepository.findAllByCompanyIdAndBiddingPackageCodeAndStateAndStatus(
                        cid, doc.getBiddingCode(), Constants.APPROVED, Constants.ENTITY_ACTIVE)
                .forEach(q -> latestByVendor.merge(String.valueOf(q.getVendorCode()), q, (a, b) ->
                        version(b) > version(a) ? b : a));
        List<SupplierQuotation> candidates = new ArrayList<>(latestByVendor.values());
        if (candidates.size() <= 1) return candidates.stream().findFirst();

        Map<Long, QuotationScore> scores = new HashMap<>();
        candidates.forEach(q -> scores.put(q.getId(), score(cid, q)));
        Comparator<SupplierQuotation> byCoverage = Comparator.comparing((SupplierQuotation q) -> scores.get(q.getId()).pricedLines())
                .reversed();
        Comparator<SupplierQuotation> byTotal = Comparator.comparing(q -> scores.get(q.getId()).total());
        Comparator<SupplierQuotation> byNewest = Comparator.comparing(
                (SupplierQuotation q) -> q.getModifiedDate() != null ? q.getModifiedDate()
                        : (q.getCreateDate() != null ? q.getCreateDate() : Instant.EPOCH))
                .reversed();
        return candidates.stream().min(byCoverage.thenComparing(byTotal).thenComparing(byNewest));
    }

    private static int version(SupplierQuotation q) {
        return q.getQuoteVersion() == null ? 0 : q.getQuoteVersion();
    }

    /** Số dòng hàng có giá (số lượng và giá bán > 0, mỗi hàng của gói tính 1 lần) và tổng tiền của báo giá. */
    private record QuotationScore(int pricedLines, java.math.BigDecimal total) {
    }

    private QuotationScore score(Long cid, SupplierQuotation q) {
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        Set<String> pricedLines = new HashSet<>();
        for (SupplierQuotationItem i : supplierQuotationItemRepository.findAllByQuotationCodeAndCompanyId(q.getQuotationCode(), cid)) {
            if (i.getStatus() != null && !Objects.equals(i.getStatus(), Constants.ENTITY_ACTIVE)) continue;
            if (i.getQuantity() == null || i.getSalePrice() == null) continue;
            if (i.getQuantity().signum() <= 0 || i.getSalePrice().signum() <= 0) continue;
            total = total.add(i.getQuantity().multiply(i.getSalePrice()));
            pricedLines.add(i.getBiddingItemId() != null ? "B" + i.getBiddingItemId() : "C" + i.getItemCode() + "#" + i.getId());
        }
        return new QuotationScore(pricedLines.size(), total);
    }

    private static String noQuotationReason(BiddingDocument doc) {
        return "Chưa chỉ định nhà cung cấp cho hồ sơ chào giá chỉ định "
                + (doc.getCode() != null ? doc.getCode() : doc.getId())
                + " và gói " + doc.getBiddingCode() + " chưa có báo giá nhà cung cấp nào được phê duyệt"
                + ". Vui lòng phê duyệt báo giá hoặc chỉ định nhà cung cấp trước khi phê duyệt";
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
        repository.save(pr);
    }

    public List<BidDocumentDto> getAll(Long cid) {
        return repository.findByCompanyId(cid).stream().map(biddingDocument -> MapperUtils.map(biddingDocument, BidDocumentDto.class)).toList();
    }

    public String sendEmailInvite(EmailSendDto dto, Long cid, String uid, Long id) {
        // Lấy thông tin bidding document
        BiddingDocument biddingDocument = repository.findById(id)
                .orElseThrow(() -> new BusinessException("Bidding Document not found"));

        // Lấy danh sách items từ bidding package
        List<BiddingPackageItem> itemList = biddingPackageItemRepository
                .findByCompanyIdAndBiddingPackageCode(cid, biddingDocument.getBiddingCode());

        // Tạo bảng HTML từ danh sách
        StringBuilder tableContent = new StringBuilder();
        for (int i = 0; i < itemList.size(); i++) {
            BiddingPackageItem item = itemList.get(i);
            tableContent.append("<tr>")
                    .append("<td>").append(i + 1).append("</td>") // STT
                    .append("<td>").append(item.getMaterialName() == null ? "" : item.getMaterialName()).append("</td>") // Tên SP
                    .append("<td>").append(item.getMaterialCode() == null ? "" : item.getMaterialCode()).append("</td>") // Mã SP
                    .append("<td>").append(item.getUnit() == null ? "" : item.getUnit()).append("</td>") // Đơn vị
                    .append("<td>").append(item.getSpecifications() == null ? "" : item.getSpecifications()).append("</td>") // Quy cách
                    .append("<td>").append(item.getQuantity() == null ? "" : item.getQuantity()).append("</td>") // Số lượng
                    .append("</tr>");
        }

        // HTML email với bảng dữ liệu
        String htmlContent = "<!DOCTYPE html>\n" +
                "<html lang=\"vi\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>Bảng Yêu Cầu Mua Hàng</title>\n" +
                "    <style>\n" +
                "        table { width: 80%; border-collapse: collapse; margin: 20px 0; }\n" +
                "        th, td { border: 1px solid black; padding: 8px; text-align: left; }\n" +
                "        th { background-color: #f2f2f2; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <h2>Danh sách yêu cầu mua hàng</h2>\n" +
                "    <table>\n" +
                "        <thead>\n" +
                "            <tr>\n" +
                "                <th>#</th>\n" +
                "                <th>Tên SP</th>\n" +
                "                <th>Mã SP</th>\n" +
                "                <th>Đơn vị</th>\n" +
                "                <th>Thông số kỹ thuật</th>\n" +
                "                <th>Số lượng</th>\n" +
                "            </tr>\n" +
                "        </thead>\n" +
                "        <tbody>\n" +
                tableContent + // Gán dữ liệu bảng vào đây
                "        </tbody>\n" +
                "    </table>\n" +
                "</body>\n" +
                "</html>";

        Map<String, Object> mappers = new HashMap<>();
        mappers.put("itemContent", htmlContent);
        mappers.put("body", dto.getBody());

        Map<String, List<String>> to = new HashMap<>();
        List<String> tos = new ArrayList<>(dto.getTos());
        to.put(EMAILS_KEY, tos);
        to.put(CC, dto.getCc());

        sendNotificationToVendor(cid, "system", mappers, Set.of(EventActionEnum.INVITE.getValue()), to, EventCodeEnum.INVITE.getValue(), dto.getAttachments());

        return "Send success";
    }

    private void sendNotificationToVendor(Long companyId, String uid,
                                          Map<String, Object> mappers, Set<String> actions,
                                          Map<String, List<String>> to, String code, List<String> attachments) {
        SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                .userId("system")
                .application("ebidding-service")
                .code(code)
                .locale("vi").actions(actions)
                .channels(Set.of(Constants.EMAIL))
                .mappers(mappers).to(to)
                .attachments(attachments)
                .build();

        eventService.sendByTemplates(companyId, uid, command);
    }

    public List<VendorEmailDto> getVendorEmails(Long cid, String biddingCode) {
        try {
            // Sử dụng service có sẵn để lấy vendors theo biddingCode
            Pageable pageable = PageRequest.of(0, 1000);
            Page<BiddingPackageVendorDto> vendorPage = biddingPackageVendorService
                    .findByBiddingPackage(cid, biddingCode, null, null, null, null, null, null, pageable);

            List<VendorEmailDto> vendorEmails = new ArrayList<>();

            for (BiddingPackageVendorDto vendor : vendorPage.getContent()) {
                if (vendor.getEmail() != null && !vendor.getEmail().isEmpty()) {
                    VendorEmailDto emailDto = VendorEmailDto.builder()
                            .vendorCode(vendor.getCode())
                            .vendorName(vendor.getFormalName())
                            .email(vendor.getEmail())
                            .build();
                    vendorEmails.add(emailDto);
                }
            }

            return vendorEmails;

        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public Map<String, Object> getFormData(Long cid, Long rootId, Long processInstanceId) {
        if (rootId == 0L && processInstanceId == 0L) {
            throw new BusinessException("rootId hoặc processInstanceId không được để trống");
        }
        BiddingDocument doc = repository.findById(rootId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy hồ sơ: " + rootId));

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        List<BiddingPackageItem> packageItems = biddingPackageItemRepository
                .findByCompanyIdAndBiddingPackageCode(cid, doc.getBiddingCode());

        List<Map<String, Object>> table = new ArrayList<>();
        int stt = 1;
        for (BiddingPackageItem item : packageItems) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("stt", stt++);
            row.put("itemName", item.getMaterialName());
            row.put("itemCode", item.getMaterialCode());
            row.put("unit", item.getUnit());
            row.put("quantity", item.getQuantity() != null ? String.format("%,.2f", item.getQuantity()) : "");
            table.add(row);
        }

        // Lấy startDate/endDate từ VendorSelectionPlan của bidding code này (nguồn chuẩn FE đang dùng)
        VendorSelectionPlan vsp = vendorSelectionPlanRepository
                .findByCompanyIdAndBiddingPackageCodeAndStatusAndVspStateNot(cid, doc.getBiddingCode(), ACTIVE_STATUS, CANCELED)
                .orElse(null);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("documentCode", doc.getCode());
        result.put("startDate", vsp != null && vsp.getStartDate() != null ? sdf.format(vsp.getStartDate()) : "");
        result.put("endDate", vsp != null && vsp.getEndDate() != null ? sdf.format(vsp.getEndDate()) : "");
        result.put("table", table);
        return result;
    }


}
