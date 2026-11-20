package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.xdp.command.*;
import com.xdp.dto.DecideCreateDto;
import com.xdp.dto.DocumentDto;
import com.xdp.dto.DocumentPortalPublicDto;
import com.xdp.dto.HistoryDocumentDto;
import com.xdp.ebiddinglib.utils.AESUtil;
import com.xdp.ebiddinglib.utils.enums.AuthorityLevelEnum;
import com.xdp.ebiddinglib.utils.enums.BiddingTypeEnum;
import com.xdp.ebiddinglib.utils.enums.DocumentTypeEnum;
import com.xdp.event.*;
import com.xdp.extern.EofficeService;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.MessageContext;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.lib.utils.StringGeneratorUtils;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.storage.share.dto.AttachmentActionResponse;
import com.xdp.storage.share.dto.AttachmentRequest;
import com.xdp.storage.share.dto.AttachmentResponse;
import com.xdp.storage.share.dto.FileRequestInfo;
import com.xdp.storage.share.external.AttachmentShareApi;
import com.xdp.user.share.UserService;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.ValidationCode;
import com.xdp.utils.enums.*;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;


@Service
@Slf4j
public class DocumentService extends BaseService<Document, String, DocumentRepository> {
    private static final Logger LOGGER = LoggerFactory.getLogger(DocumentService.class);
    @Value("${nspace.service.storage.URL}")
    public String storageURL;

    @Value("${nspace.service.storage.PREVIEW_URL:nothing}")
    public String storagePreviewPublicUrl;
    @Value("${nspace.encrypt.key:1234567890123456}")
    public String cryptKey; //16bytes
    private final String cryptSalt = "12345678";
    private final String cryptIV = "1234567890123456"; //16bytes

    private final EstimateAppraisalRepository estimateAppraisalRepository;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageLetterRepository biddingPackageLetterRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ActionHistoryRepository actionHistoryRepository;
    private final RequestHistoryRepository requestHistoryRepository;
    private final StateHistoryRepository stateHistoryRepository;
    private final VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private final DaReportRepository daReportRepository;
    private final BiddingDocumentRepository biddingDocumentRepository;
    private final ProcurementRequestRepo procurementRequestRepo;
    private final InvoiceRepository invoiceRepository;
    private final BiddingReportRepository biddingReportRepository;
    private final NegotiationContractReportDetailRepository negotiationContractReportDetailRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final DeliveryOrderRepository deliveryOrderRepository;
    private final PaymentInfoRepository paymentInfoRepository;
    private final NegotiationContractReportRepository negotiationContractReportRepository;
    private final AppraisalBiddingDocumentRepository appraisalBiddingDocumentRepository;
    private final ContractRepo contractRepo;


    private final EofficeService eofficeService;
    private final UserService userService;

    private final PushToSap pushToSap;

    private final DispatchService dispatchService;

    private final AttachmentShareApi attachmentShareApi;

    public DocumentService(DocumentRepository repository,
                           EstimateAppraisalRepository _estimateAppraisalRepository,
                           BiddingPackageRepository biddingPackageRepository,
                           BiddingPackageLetterRepository _biddingPackageLetterRepository,
                           ApplicationEventPublisher applicationEventPublisher,
                           ActionHistoryRepository actionHistoryRepository,
                           RequestHistoryRepository requestHistoryRepository,
                           StateHistoryRepository stateHistoryRepository, VendorSelectionPlanRepository vendorSelectionPlanRepository, DaReportRepository daReportRepository, BiddingDocumentRepository biddingDocumentRepository, NegotiationLetterDetailRepository negotiationLetterDetailRepository, NegotiationContractReportRepository negotiationContractReportRepository, ProcurementRequestRepo procurementRequestRepo, InvoiceRepository invoiceRepository, BiddingReportRepository biddingReportRepository, NegotiationContractReportDetailRepository negotiationContractReportDetailRepository, PurchaseOrderRepository purchaseOrderRepository, DeliveryOrderRepository deliveryOrderRepository, PaymentInfoRepository paymentInfoRepository, NegotiationContractReportRepository negotiationContractReportRepository1, AppraisalBiddingDocumentRepository appraisalBiddingDocumentRepository, ContractRepo contractRepo, EofficeService eofficeService, UserService userService,
                           DispatchService dispatchService,
                           AttachmentShareApi attachmentShareApi,
                           PushToSap pushToSap) {
        super(repository);
        this.estimateAppraisalRepository = _estimateAppraisalRepository;
        this.biddingPackageRepository = biddingPackageRepository;
        this.biddingPackageLetterRepository = _biddingPackageLetterRepository;
        this.applicationEventPublisher = applicationEventPublisher;
        this.actionHistoryRepository = actionHistoryRepository;
        this.requestHistoryRepository = requestHistoryRepository;
        this.stateHistoryRepository = stateHistoryRepository;
        this.vendorSelectionPlanRepository = vendorSelectionPlanRepository;
        this.daReportRepository = daReportRepository;
        this.biddingDocumentRepository = biddingDocumentRepository;
        this.procurementRequestRepo = procurementRequestRepo;
        this.invoiceRepository = invoiceRepository;
        this.biddingReportRepository = biddingReportRepository;
        this.negotiationContractReportDetailRepository = negotiationContractReportDetailRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.deliveryOrderRepository = deliveryOrderRepository;
        this.paymentInfoRepository = paymentInfoRepository;
        this.negotiationContractReportRepository = negotiationContractReportRepository1;
        this.appraisalBiddingDocumentRepository = appraisalBiddingDocumentRepository;
        this.contractRepo = contractRepo;
        this.eofficeService = eofficeService;
        this.userService = userService;
        this.dispatchService = dispatchService;
        this.attachmentShareApi = attachmentShareApi;
        this.pushToSap = pushToSap;
    }

    private String encodeSecret(String plainText) throws Exception {
//        IvParameterSpec ivParameterSpec = AESUtil.generateIv();
        IvParameterSpec ivParameterSpec = new IvParameterSpec(cryptIV.getBytes("UTF-8"));
        SecretKey key = AESUtil.getKeyFromPassword(cryptKey, cryptSalt);
        return AESUtil.encryptPasswordBased(plainText, key, ivParameterSpec);
    }

    private String decodeSecret(String cipherText) throws Exception {
//        IvParameterSpec ivParameterSpec = AESUtil.generateIv();
        IvParameterSpec ivParameterSpec = new IvParameterSpec(cryptIV.getBytes("UTF-8"));
        SecretKey key = AESUtil.getKeyFromPassword(cryptKey, cryptSalt);
        return AESUtil.decryptPasswordBased(cipherText, key, ivParameterSpec);
    }

    public List<DocumentDto> filterForBiddingEvaluation(String refId, List<String> docTypes) {
//        List<String> refTypes = Arrays.asList("BiddingPackageLetter", "BiddingDocument");

        if (docTypes == null || docTypes.isEmpty()) {
            docTypes = null;
        }

        List<Document> docs = repository.findForBiddingEvaluation(refId, docTypes, Constants.ENTITY_ACTIVE);
        return MapperUtils.map(docs, DocumentDto.class);
    }

    public Page<DocumentDto> filter2(Long companyId, String userId, Map<String, Object> filter, Pageable pageable) {

        Page<Document> docs;

        Map<String, Object> userDataPermission = userService.getUserDataPermission(companyId, userId, null, null, null, null);

        if (filter != null && !filter.isEmpty()) {
            Long cid = Long.valueOf((String) filter.getOrDefault("companyId", companyId.toString()));
            String biddingPackageCode = filter.containsKey("biddingPackageCode") ? String.valueOf(filter.get("biddingPackageCode")) : null;
            String refId = filter.containsKey("refId") ? String.valueOf(filter.get("refId")) : null;
            String refType = filter.containsKey("refType") ? String.valueOf(filter.get("refType")) : null;
            String contentType = filter.containsKey("contentType") ? String.valueOf(filter.get("contentType")) : null;
            String type = filter.containsKey("type") ? String.valueOf(filter.get("type")) : null;
            String state = filter.containsKey("state") ? String.valueOf(filter.get("state")) : null;
            docs = repository.fitler(cid, biddingPackageCode, refId, refType, contentType, type, state, pageable);
        } else {
            docs = repository.findAll(pageable);
        }
        List<DocumentDto> dtos = MapperUtils.map(docs.getContent(), DocumentDto.class);
        return new PageImpl<>(dtos, pageable, docs.getTotalElements());
    }

    public Document updateOrCreate(byte[] payload, String userId, Long companyId) {
        try {
            JsonObject data = Buffer.buffer(payload).toJsonObject();
            Document entity = data.mapTo(Document.class);

            Document document = repository.findByRefTypeAndRefIdAndContentTypeAndContentIdAndTypeAndStatus(
                            entity.getRefType(), entity.getRefId(), entity.getContentType(), entity.getContentId(),
                            entity.getType(), Constants.ENTITY_ACTIVE)
                    .orElse(entity);

            if (document.isNew()) {
                document = this.create(payload, userId, companyId);
                // BaseEntity.isNew chỉ chuyển false ở @PostLoad (không có @PostPersist): entity vừa tạo vẫn
                // isNew = true → repository.save bên dưới gọi persist trên entity đã detached
                // ("Detached entity passed to persist"). Nạp lại từ DB để có bản đã quản lý (isNew = false).
                String createdId = document.getId();
                document = repository.findById(createdId)
                        .orElseThrow(() -> new IllegalStateException("Không tìm thấy document vừa tạo: " + createdId));

            } else {
                document = this.update(document.getId(), payload, userId, companyId);
            }

            if (document.getState() == null) document.setState(DocumentStatusEnum.DRAFT.getValue());
            if (document.getAgreeState() == null) document.setAgreeState(DocumentStatusEnum.DRAFT.getValue());

            // encrypt password to aes
            if (entity.getSecret() != null) document.setSecret(encodeSecret(entity.getSecret()));

            if (entity.getCreateBy() != null) document.setCreateBy(entity.getCreateBy());

            document = repository.save(document);

            // Tạo số quyết định trong bảng Decision trong master data, gắn với refType, refId
            if (document.getState().equals(EOStateEnum.APPROVED.getValue()) && document.getCode() != null) {
                DecideCreateDto dto = DecideCreateDto.builder()
                        .ebiddingType(document.getType()) // loại quyết định hoặc công văn
                        .number(document.getCode())
                        .releaseDate(document.getApprovedDate())
                        .releaseOffice(document.getAuthorLevel()) // cấp thẩm quyền
                        .description(document.getNotes()) // or getContent
                        .effectDate(document.getApprovedDate())
                        .refType(document.getRefType())
                        .refId(document.getRefId())
                        .biddingPackageCode(document.getBiddingPackageCode())
//                        .filterOption(requestHistory.getFilterOption())
                        .letterType(document.getType())
//                        .refOption(requestHistory.getRefOption())
                        .build();

                applicationEventPublisher.publishEvent(new AsyncCreateDecisionEvent(this, document.getCompanyId(), 0, "CREATE_DECISION", dto));
            }

            return document;

        } catch (Exception ex) {
            Log.error(ex.getMessage());
            throw new BusinessException(BusinessCode.request_error);
        }
    }

    private List<String> estimateAppraisalIdsByBiddingPackageCode(String biddingPackageCode) {
        Optional<BiddingPackage> biddingPackage = biddingPackageRepository.findByCodeAndStatus(biddingPackageCode, Constants.ENTITY_ACTIVE);
        if (biddingPackage.isEmpty()) {
            return new ArrayList<>();
        }
        List<String> prNumbers = List.of(biddingPackage.get().getPrNumbers().split(","));
        return estimateAppraisalRepository.findAllByPrNumberInAndStatusAndStateNot(prNumbers, Constants.ENTITY_ACTIVE);
    }

    public Page<DocumentDto> filterByRef(Long cid, String uid, String refType, String refId, String createBy, Pageable pageable) {
        Page<Document> docs;
        if (Objects.equals(refType, BiddingPackage.class.getSimpleName())) {
            List<String> ids = estimateAppraisalIdsByBiddingPackageCode(refId);
            if (ids.isEmpty()) {
                docs = repository.findByBiddingPackageCodeAndStatus(refId, Constants.ENTITY_ACTIVE, pageable);
            } else {
                // lấy thêm file từ thẩm định dự toán
                docs = repository.findByBiddingPackageCodeAndEstimatedAndStatus(refId, ids, Constants.ENTITY_ACTIVE, pageable);
            }
        } else {
            // loại đi các file do nhà thầu up lên nếu hiển thị trong admin hoặc chỉ hiển thị portal
            Set<String> docTypeSubmitPortal = new HashSet<>(Arrays.asList(
//                    "DOC_TYPE_ADDITIONAL_ATTEND_BIDDING_DOCUMENTARY",
                    "DOC_TYPE_ATTEND_BIDDING_DOCUMENTARY",
                    "DOC_TYPE_TECHNICAL_ATTEND_BIDDING_DOCUMENTARY",
                    "DOC_TYPE_FINANCIAL_ATTEND_BIDDING_DOCUMENTARY"));

            docs = repository.findByRefTypeAndRefIdAndStatus(refType, refId, createBy, Constants.ENTITY_ACTIVE, pageable);
        }
        List<DocumentDto> dtos = MapperUtils.map(docs.getContent(), DocumentDto.class);
        List<DocumentDto> result = new ArrayList<>();
        Set<String> documentTypes = new HashSet<>();
        Map<String, Integer> documentTypesCount = new HashMap<>();
        Map<String, String> reasonLast = new HashMap<>();
        Set<Integer> maxSet = new HashSet<>();
        for (DocumentDto item : dtos) {
            if (item.getType() == null) continue;
            documentTypes.add(item.getType());
            String key = item.getType().concat(item.getCreateBy()).concat(refId);
            Integer count = getUploadDocument(cid, uid, key, "PORTAL");
            documentTypesCount.put(item.getType(), count);
            reasonLast.put(item.getType(), "");
            item.setCount(count);
            if (count != 1) {
                maxSet.add(count);
            }
        }
        int max = 1;
        if (maxSet.size() > 0) {
            max = Collections.max(maxSet);
        }

        if (createBy == null) {
            createBy = "";
        }
        for (String item : documentTypes) {
            DocumentDto documentDto = new DocumentDto();
            documentDto.setType(item);
            for (int i = 0; i < documentTypesCount.get(item); i++) {

                List<StateHistory> stateHistory = stateHistoryRepository.findByCompanyIdAndRefTypeAndRefIdOrderByCreateDateDesc(
                        cid, Document.class.getSimpleName(), createBy.concat(refId).concat(item).concat(String.valueOf(i + 1)));
                if (stateHistory.size() > 0) {
                    reasonLast.put(item, stateHistory.get(stateHistory.size() - 1).getContent());
                }
            }
        }

        for (DocumentDto item : dtos) {
            if (item.getType() == null) continue;

            item.setReason(reasonLast.get(item.getType()));
            if (item.getCount() != 1) {
                item.setCount(max);
            }
        }
        return new PageImpl<>(dtos, pageable, docs.getTotalElements());
    }

    private static final Map<String, String> REF_RELATION = Map.ofEntries(
            Map.entry("BiddingPackage", "purchase_request"),
            Map.entry("VendorSelectionPlan", "BiddingPackage"),
            Map.entry("DocumentAppraisalReport", "VendorSelectionPlan"),
            Map.entry("BiddingDocument", "DocumentAppraisalReport"),
            Map.entry("AppraisalBiddingDocument", "BiddingDocument"),
            Map.entry("BiddingPackageLetter", "AppraisalBiddingDocument"),
            Map.entry("NegotiationContractReport", "BiddingPackageLetter"),
            Map.entry("BiddingReport", "NegotiationContractReport"),
            Map.entry("purchase_order", "BiddingReport"),
            Map.entry("DeliveryOrder", "purchase_order"),
            Map.entry("Invoice", "DeliveryOrder"),
            Map.entry("ebid_payment", "Invoice")
    );

    private Map<String, List<String>> getLinkedRefs(String refType, String refIdOrCode, boolean isCreated, String biddingPackageCode) {
        Map<String, List<String>> refs = new LinkedHashMap<>();
        // 🔹 Tầng đầu tiên: fallback code nếu đang tạo mới
        List<String> currentRefIds;
        if (isCreated && codeValid(biddingPackageCode)) {
            currentRefIds = List.of(biddingPackageCode); // fallback code đầu tiên
        } else if (codeValid(refIdOrCode)) {
            currentRefIds = List.of(refIdOrCode);
        } else {
            currentRefIds = Arrays.asList(refIdOrCode); // hoặc empty
        }
        refs.put(refType, currentRefIds);

// Các tầng tiếp theo
        boolean firstLevel = true; // đánh dấu tầng đầu tiên

        while (REF_RELATION.containsKey(refType)) {
            String parentRefType = REF_RELATION.get(refType);
            List<String> parentIds = new ArrayList<>();

            for (String idOrCode : currentRefIds) {
                List<String> parent;
                if (firstLevel && isCreated && codeValid(biddingPackageCode)) {
                    // Tầng đầu tiên, fallback code
                    parent = findParentId(refType, idOrCode, true, biddingPackageCode);
                } else {
                    // Tầng tiếp theo: tìm theo dữ liệu thực
                    parent = findParentId(refType, idOrCode, false, null);
                }

                if (parent != null && !parent.isEmpty()) {
                    parentIds.addAll(parent);
                }
            }

            if (parentIds.isEmpty()) break;

            refs.put(parentRefType, parentIds);
            refType = parentRefType;
            currentRefIds = parentIds;
            firstLevel = false; // từ tầng sau isCreated luôn false
        }

        return refs;
    }

    private boolean codeValid(String code) {
        return code != null && !code.isBlank();
    }


    private List<String> findParentId(String childType, String childId, boolean isCreated, String code) {
        switch (childType) {
            case "AppraisalBiddingDocument":
                List<String> appraisalResult = new ArrayList<>();
                if (isCreated && codeValid(code)) {
                    appraisalResult.add(code); // fallback code tầng đầu tiên
                }
                try {
                    List<Long> ids = Arrays.stream(childId.split(",")).map(Long::valueOf).toList();
                    List<AppraisalBiddingDocument> docs = appraisalBiddingDocumentRepository.findAllById(ids);
                    for (AppraisalBiddingDocument doc : docs) {
                        String bpCode = doc.getBiddingCode();
                        if (bpCode != null) {
                            List<String> vsIds = biddingDocumentRepository
                                    .findByBiddingCodeIn(List.of(bpCode))
                                    .stream().map(vsp -> String.valueOf(vsp.getId())).toList();
                            if (!vsIds.isEmpty()){
                                appraisalResult.addAll(vsIds);
                            } else {
                                return List.of(bpCode);
                            }
                        }
                    }
                } catch (NumberFormatException e) {
                    List<String> ids = Arrays.stream(childId.split(",")).map(String::valueOf).toList();
                    List<AppraisalBiddingDocument> docs = appraisalBiddingDocumentRepository.findByBiddingCodeIn(ids);
                    if (docs.isEmpty()) {
                        return ids;
                    }
                    for (AppraisalBiddingDocument doc : docs) {
                        String bpCode = doc.getBiddingCode();
                        if (bpCode != null) {
                            List<String> vsIds = biddingDocumentRepository
                                    .findByBiddingCodeIn(List.of(bpCode))
                                    .stream().map(vsp -> String.valueOf(vsp.getId())).toList();
                            if (!vsIds.isEmpty()) {
                                appraisalResult.addAll(vsIds);
                            } else {
                                return ids;
                            }
                        }
                    }
                }
                return appraisalResult;

            case "BiddingDocument":
                List<String> result = new ArrayList<>();
                if (isCreated && codeValid(code)) {
                    result.add(code); // fallback code tầng đầu tiên
                }
                try {
                    List<Long> ids = Arrays.stream(childId.split(",")).map(Long::valueOf).toList();
                    List<BiddingDocument> docs = biddingDocumentRepository.findAllById(ids);
                    for (BiddingDocument doc : docs) {
                        String bpCode = doc.getBiddingCode();
                        if (bpCode != null) {
                            Optional<VendorSelectionPlan> listPlans = vendorSelectionPlanRepository.findByBiddingPackageCodeAndVspState(bpCode, "APPROVED");
                            if (!listPlans.isEmpty()) {
                                List<String> vdIds = listPlans.stream().map(VendorSelectionPlan::getAppraisalId).map(String:: valueOf).toList();
                                return  vdIds;
                            } else {
                                List<String> vsIds = daReportRepository
                                        .findByBiddingPackageCodeIn(List.of(bpCode))
                                        .stream().map(vsp -> String.valueOf(vsp.getId())).toList();
                                if (!vsIds.isEmpty()) {
                                    result.addAll(vsIds);
                                } else {
                                    return List.of(bpCode);
                                }
                            }
                        }
                    }
                } catch (NumberFormatException e) {
                    List<String> ids = Arrays.stream(childId.split(",")).map(String::valueOf).toList();
                    List<BiddingDocument> docs = biddingDocumentRepository.findByBiddingCodeIn(ids);
                    if (docs.isEmpty()) {
                        return ids;
                    }
                    for (BiddingDocument doc : docs) {
                        String bpCode = doc.getBiddingCode();
                        if (bpCode != null) {
                            Optional<VendorSelectionPlan> listPlans = vendorSelectionPlanRepository.findByBiddingPackageCodeAndVspState(bpCode, "APPROVED");
                            if (!listPlans.isEmpty()) {
                                List<String> vdIds = listPlans.stream().map(VendorSelectionPlan::getAppraisalId).map(String:: valueOf).toList();
                                return  vdIds;
                            } else {
                                List<String> vsIds = daReportRepository
                                        .findByBiddingPackageCodeIn(List.of(bpCode))
                                        .stream().map(vsp -> String.valueOf(vsp.getId())).toList();
                                if (!vsIds.isEmpty()) {
                                    result.addAll(vsIds);
                                } else {
                                    return ids;
                                }
                            }
                        }
                    }
                }
                return result;

            case "VendorSelectionPlan":
                List<String> results = new ArrayList<>();
                if (isCreated && codeValid(code)) {
                    results.add(code); // fallback code tầng đầu tiên
                }
                try {
                    List<Long> ids = Arrays.stream(childId.split(",")).map(Long::valueOf).toList();
                    List<VendorSelectionPlan> plans = vendorSelectionPlanRepository.findAllById(ids);
                    for (VendorSelectionPlan plan : plans) {
                        if (plan.getBiddingPackageCode() != null) results.add(plan.getBiddingPackageCode());
                    }
                    return results;
                } catch (NumberFormatException e) {
                    List<String> ids = Arrays.stream(childId.split(",")).map(String::valueOf).toList();
                    List<VendorSelectionPlan> plans = vendorSelectionPlanRepository.findByBiddingPackageCodeInAndVspState(ids, "APPROVED");
                    if (plans.isEmpty()) {
                        return ids;
                    }
                    for (VendorSelectionPlan plan : plans) {
                        if (plan.getBiddingPackageCode() != null) results.add(plan.getBiddingPackageCode());
                    }
                    return results;
                }
            case "BiddingPackage":
                List<String> resultsBp = new ArrayList<>();
                List<String> ids = Arrays.stream(childId != null ? childId.split(",") : new String[0])
                        .map(String::trim)
                        .filter(s -> !s.isBlank())
                        .toList();

                // 🔹 Nếu đang tạo mới, code truyền xuống là mã PR
                if (isCreated && codeValid(code)) {
                    // Fallback: BiddingPackage dùng code truyền xuống
                    resultsBp.add(code);
                    List<String> codePr = Arrays.stream(code != null ? code.split(",") : new String[0])
                            .map(String::trim)
                            .filter(s -> !s.isBlank())
                            .toList();
                    // ✅ Nhưng vẫn tìm luôn ID thật của purchase_request để tầng cha xử lý
                    List<String> prIds = procurementRequestRepo.findByPrCodeIn(codePr).stream()
                            .map(pr -> String.valueOf(pr.getId()))
                            .toList();

                    return prIds; // để tầng cha ("purchase_request") nhận đúng ID
                }
                // 🔹 Nếu là ID BiddingPackage thì tìm cha qua BiddingPackageRepository
                List<BiddingPackage> packages = biddingPackageRepository.findByCodeIn(ids);
                for (BiddingPackage pkg : packages) {
                    if (pkg.getPrNumbers() != null) {
                        resultsBp.addAll(Arrays.asList(pkg.getPrNumbers().split(",")));
                    }
                }
                return procurementRequestRepo.findByPrCodeIn(resultsBp).stream()
                        .map(pr -> String.valueOf(pr.getId()))
                        .toList();
            case "purchase_request":
                return Arrays.asList(childId.split(","));

            case "BiddingPackageLetter":
                List<String> letterResult = new ArrayList<>();
                if (isCreated && codeValid(code)) {
                    letterResult.add(code); // fallback code tầng đầu tiên
                }
                try {
                    List<Long> letterIds = Arrays.stream(childId.split(",")).map(Long::valueOf).toList();
                    List<BiddingPackageLetter> letters = biddingPackageLetterRepository.findAllById(letterIds);
                    for (BiddingPackageLetter letter : letters) {
                        String bpCode = letter.getBiddingPackageCode();
                        if (bpCode != null) {
                            List<String> daIds = appraisalBiddingDocumentRepository.findByBiddingCodeIn(List.of(bpCode))
                                    .stream().map(da -> String.valueOf(da.getId())).toList();
                            if (daIds.isEmpty()) letterResult.add(bpCode);
                            else return List.of(bpCode);
                        }
                    }
                } catch (NumberFormatException e) {
                    List<String> letterIds = Arrays.stream(childId.split(",")).map(String::valueOf).toList();
                    List<BiddingPackageLetter> letters = biddingPackageLetterRepository.findByBiddingPackageCodeIn(letterIds);
                    if (letters.isEmpty()) {
                        return letterIds;
                    }
                    for (BiddingPackageLetter letter : letters) {
                        String bpCode = letter.getBiddingPackageCode();
                        if (bpCode != null) {
                            List<String> daIds = appraisalBiddingDocumentRepository.findByBiddingCodeIn(List.of(bpCode))
                                    .stream().map(da -> String.valueOf(da.getId())).toList();
                            if (daIds.isEmpty()) letterResult.add(bpCode);
                            else return letterIds;
                        }
                    }
                }
                return letterResult;

            case "NegotiationContractReport":
                List<String> negoResult = new ArrayList<>();
                if (isCreated && codeValid(code)) {
                    negoResult.add(code); // fallback code tầng đầu tiên
                }
                try {
                    List<Long> negotiationIds = Arrays.stream(childId.split(",")).map(Long::valueOf).toList();
                    List<NegotiationContractReportDetail> details = negotiationContractReportDetailRepository.findAllById(negotiationIds);
                    for (NegotiationContractReportDetail detail : details) {
                        String biddingCode = detail.getBiddingCode();
                        if (biddingCode != null) {
                            List<String> bpLetterIds = biddingPackageLetterRepository.findByBiddingPackageCodeIn(List.of(biddingCode))
                                    .stream().map(bpLetter -> String.valueOf(bpLetter.getId())).toList();
                            if (bpLetterIds.isEmpty()) negoResult.add(biddingCode);
                            else negoResult.addAll(bpLetterIds);
                        }
                    }
                } catch (NumberFormatException e) {
                    List<String> negotiationIds = Arrays.stream(childId.split(",")).map(String::valueOf).toList();
                    List<NegotiationContractReport> details = negotiationContractReportRepository.findByBiddingCodeIn(negotiationIds);
                    if (details.isEmpty()) {
                        return negotiationIds;
                    }
                    for (NegotiationContractReport detail : details) {
                        String biddingCode = detail.getBiddingCode();
                        if (biddingCode != null) {
                            List<String> bpLetterIds = biddingPackageLetterRepository.findByBiddingPackageCodeIn(List.of(biddingCode))
                                    .stream().map(bpLetter -> String.valueOf(bpLetter.getId())).toList();
                            if (bpLetterIds.isEmpty()) negoResult.add(biddingCode);
                            else return negotiationIds;
                        }
                    }
                }
                return negoResult;

            case "DocumentAppraisalReport":
                List<String> appraisalResults = new ArrayList<>();
                if (isCreated && codeValid(code)) {
                    appraisalResults.add(code); // fallback code tầng đầu tiên
                }
                try {
                    List<Long> reportIds = Arrays.stream(childId.split(",")).map(Long::valueOf).toList();
                    List<DocumentAppraisalReport> reports = daReportRepository.findAllById(reportIds);
                    if (reports.isEmpty()) {
                        List<Long> bdIds = vendorSelectionPlanRepository.findByAppraisalIdInAndVspState(reportIds, "APPROVED")
                                .stream().map(VendorSelectionPlan::getId).toList();
                        return bdIds.stream().map(String :: valueOf).toList();
                    }
                    for (DocumentAppraisalReport report : reports) {
                        String bpCode = report.getBiddingPackageCode();
                        if (bpCode != null) {
                            List<String> bdIds = vendorSelectionPlanRepository.findByBiddingPackageCodeInAndVspState(List.of(bpCode), "APPROVED")
                                    .stream().map(bd -> String.valueOf(bd.getId())).toList();
                            if (bdIds.isEmpty()) appraisalResults.add(bpCode);
                            else appraisalResults.addAll(bdIds);
                        }
                    }
                } catch (NumberFormatException e) {
                    List<String> reportIds = Arrays.stream(childId.split(",")).map(String::valueOf).toList();
                    List<DocumentAppraisalReport> reports = daReportRepository.findByBiddingPackageCodeIn(reportIds);
                    if (reports.isEmpty()){
                        return reportIds;
                    }
                    for (DocumentAppraisalReport report : reports) {
                        String bpCode = report.getBiddingPackageCode();
                        if (bpCode != null) {
                            List<String> bdIds = vendorSelectionPlanRepository.findByBiddingPackageCodeInAndVspState(List.of(bpCode), "APPROVED")
                                    .stream().map(bd -> String.valueOf(bd.getId())).toList();
                            if (bdIds.isEmpty()) appraisalResults.add(bpCode);
                            else return reportIds;
                        }
                    }
                }
                return appraisalResults;

            case "BiddingReport":
                List<String> reportResult = new ArrayList<>();
                // 🔹 Fallback code tầng đầu tiên nếu đang tạo mới
                if (isCreated && codeValid(code)) {
                    reportResult.add(code);
                }
                try {
                    if (childId == null || childId.trim().isEmpty()) {
                        return Collections.emptyList();
                    }

                    List<Long> reportIds = Arrays.stream(childId.split(","))
                            .map(Long::valueOf)
                            .toList();
                    List<BiddingReport> reports = biddingReportRepository.findAllById(reportIds);

                    for (BiddingReport report : reports) {
                        String bpCode = report.getBiddingPackageCode();
                        if (bpCode != null) {
                            List<String> ncrIds = negotiationContractReportDetailRepository.findByBiddingCodeIn(List.of(bpCode))
                                    .stream()
                                    .map(ncr -> String.valueOf(ncr.getId()))
                                    .toList();
                            if (ncrIds.isEmpty()) reportResult.add(report.getBiddingPackageId());
                            else reportResult.addAll(ncrIds);
                        }
                    }
                } catch (NumberFormatException e) {
                    // Nếu childId không phải ID, fallback tìm theo code
                    List<String> reportIds = Arrays.stream(childId.split(","))
                            .map(String::valueOf)
                            .toList();
                    List<BiddingReport> reports = biddingReportRepository.findByBiddingPackageCodeIn(reportIds);
                    if (reports.isEmpty()) {
                        return reportIds;
                    }
                    for (BiddingReport report : reports) {
                        String bpCode = report.getBiddingPackageCode();
                        if (bpCode != null) {
                            List<String> ncrIds = negotiationContractReportDetailRepository.findByBiddingCodeIn(List.of(bpCode))
                                    .stream()
                                    .map(ncr -> String.valueOf(ncr.getId()))
                                    .toList();
                            if (ncrIds.isEmpty()) reportResult.add(bpCode);
                            else return reportIds;
                        }
                    }
                }

                return reportResult;


            case "Invoice":
                List<String> invoiceResult = new ArrayList<>();
                if (isCreated && codeValid(code)) {
                    invoiceResult.add(code); // fallback code tầng đầu tiên
                }
                try {
                    List<Long> invoiceIds = Arrays.stream(childId.split(",")).map(Long::valueOf).toList();
                    List<Invoice> invoices = invoiceRepository.findAllById(invoiceIds);
                    List<Long> prIds = invoices.stream()
                            .map(Invoice::getPurchaseRequisitionId)
                            .filter(Objects::nonNull)
                            .map(Long::valueOf)
                            .toList();
                    if (!prIds.isEmpty()) {
                        invoiceResult.addAll(deliveryOrderRepository.findByReferenceObjectIdIn(prIds)
                                .stream().map(doItem -> String.valueOf(doItem.getId())).toList());
                    }
                } catch (NumberFormatException e) {
                    // fallback rỗng hoặc có thể parse code
                    List<String> invoiceIds = Arrays.stream(childId.split(",")).map(String::valueOf).toList();
                    List<Invoice> invoices = invoiceRepository.findByPurchaseOrderCodeIn(invoiceIds);
                    if (invoices.isEmpty()) {
                        return invoiceIds;
                    }
                    List<Long> prIds = invoices.stream()
                            .map(Invoice::getPurchaseRequisitionId)
                            .filter(Objects::nonNull)
                            .map(Long::valueOf)
                            .toList();
                    if (!prIds.isEmpty()) {
                        invoiceResult.addAll(deliveryOrderRepository.findByReferenceObjectIdIn(prIds)
                                .stream().map(doItem -> String.valueOf(doItem.getId())).toList());
                    }
                    return invoiceResult;
                }
                return invoiceResult;

            case "purchase_order":
                List<String> orderResult = new ArrayList<>();
                if (isCreated && codeValid(code)) {
                    orderResult.add(code); // fallback code tầng đầu tiên
                }
                try {
                    List<Long> poIds = Arrays.stream(childId.split(",")).map(Long::valueOf).toList();
                    List<PurchaseOrder> purchaseOrders = purchaseOrderRepository.findByIdIn(new HashSet<>(poIds));
                    for (PurchaseOrder po : purchaseOrders) {
                        String refItemId = po.getReferenceItemId();
                        if (refItemId == null) continue;
                        // HĐ eContract: id thuộc contract-service, không tra bảng hợp đồng eBidding
                        // (trùng id thì ra nhầm HĐ cũ) — xử lý như HĐ không có gói thầu.
                        if ("ECONTRACT".equalsIgnoreCase(po.getObjectType())) {
                            orderResult.add(code);
                            return orderResult;
                        }
                        if (refItemId != null && refItemId.matches("\\d+")) {
                            // là số → Long
                            Long contactId = Long.valueOf(refItemId);
                            // tìm theo contact
                            Contract contract = contractRepo.findById(contactId).orElse(null);
                            if (contract == null || contract.getBiddingPackageCode() == null) {
                                orderResult.add(code);
                                return orderResult;
                            }
                            List<String> brIds = biddingReportRepository.findByBiddingPackageCode(contract.getBiddingPackageCode())
                                    .map(br -> List.of(String.valueOf(br.getId())))
                                    .orElse(List.of(contract.getBiddingPackageCode()));
                            orderResult.addAll(brIds);
                        } else if (refItemId != null) {
                            BiddingPackage bp = biddingPackageRepository.findById(refItemId).orElse(null);
                            if (bp == null || bp.getCode() == null) {
                                orderResult.add(code);
                                return orderResult;
                            }
                            List<String> brIds = biddingReportRepository.findByBiddingPackageCode(bp.getCode())
                                    .map(br -> List.of(String.valueOf(br.getId())))
                                    .orElse(List.of(bp.getCode()));
                            orderResult.addAll(brIds);
                        }
                    }
                } catch (NumberFormatException e) {
                    List<String> bp = biddingPackageRepository.findByCodeIn(List.of(childId))
                            .stream().map(BiddingPackage::getCode).toList();
                    return biddingReportRepository.findByBiddingPackageCodeIn(bp)
                            .stream().map(doItem -> String.valueOf(doItem.getId())).toList();
                }
                return orderResult;

            case "delivery_order":
                List<String> deliveryResult = new ArrayList<>();
                if (isCreated && codeValid(code)) {
                    deliveryResult.add(code); // fallback code tầng đầu tiên
                }
                try {
                    List<Long> deliveryIds = Arrays.stream(childId.split(",")).map(Long::valueOf).toList();
                    List<DeliveryOrder> deliveryOrders = deliveryOrderRepository.findAllById(deliveryIds);
                    for (DeliveryOrder d : deliveryOrders) {
                        Long poId = d.getReferenceObjectId();
                        if (poId != null) {
                            purchaseOrderRepository.findById(poId).ifPresent(po -> deliveryResult.add(String.valueOf(po.getId())));
                        }
                    }
                } catch (NumberFormatException e) {
                    return deliveryResult;
                }
                return deliveryResult;

            case "bid_payment":
                List<String> paymentResult = new ArrayList<>();
                if (isCreated && codeValid(code)) {
                    paymentResult.add(code); // fallback code tầng đầu tiên
                }
                try {
                    PaymentInfor paymentInfor = paymentInfoRepository.findById(Long.valueOf(childId)).orElse(null);
                    if (paymentInfor != null) {
                        paymentResult.addAll(invoiceRepository.findAllByPaymentInforIdAndState(paymentInfor.getId(), "APPROVED")
                                .stream().map(inv -> String.valueOf(inv.getId())).toList());
                    }
                } catch (NumberFormatException e) {
                    return paymentResult;
                }
                return paymentResult;


            default:
                return List.of(childId);
        }
    }

    public Page<DocumentDto> filterByRefs(Long cid, String uid, String refType, String refId, String createBy, String biddingPackageCode, boolean isCreated, Pageable pageable) {
        //  Lấy danh sách refType và refId liên kết động (chuỗi quy trình)
        Map<String, List<String>> linkedRefs = getLinkedRefs(refType, refId, isCreated, biddingPackageCode);

        // Loại bỏ các entry null hoặc rỗng
        linkedRefs.entrySet().removeIf(e -> e.getValue() == null || e.getValue().isEmpty());
        // Lấy danh sách tất cả các loại ref
        List<String> refTypes = new ArrayList<>(linkedRefs.keySet());

        // Gộp tất cả refId từ các list con vào 1 list duy nhất
        List<String> refIds = linkedRefs.values().stream()
                .flatMap(Collection::stream)
                .distinct()
                .collect(Collectors.toList());
        List<String> states = Arrays.asList("Completed", "Published", "Recalled");
        //  Chỉ lấy tài liệu có trạng thái Completed, PUBLISH
        Page<Document> docs = repository.findByRefTypeInAndRefIdInAndState(
                refTypes,
                refIds,
                states,
                pageable
        );

        // --- Map sang DTO ---
        List<DocumentDto> dtos = MapperUtils.map(docs.getContent(), DocumentDto.class);

        // --- Bổ sung count và reason (giữ logic cũ) ---
        Map<String, Integer> documentTypesCount = new HashMap<>();
        Map<String, String> reasonLast = new HashMap<>();
        Set<Integer> maxSet = new HashSet<>();
        Set<String> documentTypes = new HashSet<>();
        Set<String> documentRefId = new HashSet<>();

        for (DocumentDto item : dtos) {
            if (item.getType() == null) continue;
            documentTypes.add(item.getType());
            documentRefId.add(item.getRefId());
            String key = item.getType().concat(item.getCreateBy()).concat(item.getRefId());
            Integer count = getUploadDocument(cid, uid, key, "PORTAL");
            documentTypesCount.put(item.getType(), count);
            reasonLast.put(item.getType(), "");
            item.setCount(count);
            if (count != 1) maxSet.add(count);
        }

        int max = maxSet.isEmpty() ? 1 : Collections.max(maxSet);
        if (createBy == null) createBy = "";

        for (String item : documentTypes) {
            for (String refIdItem : documentRefId) {
                for (int i = 0; i < documentTypesCount.get(item); i++) {
                    List<StateHistory> stateHistory = stateHistoryRepository.findByCompanyIdAndRefTypeAndRefIdOrderByCreateDateDesc(
                            cid, Document.class.getSimpleName(),
                            createBy.concat(refIdItem).concat(item).concat(String.valueOf(i + 1))
                    );
                    if (!stateHistory.isEmpty()) {
                        reasonLast.put(item, stateHistory.get(stateHistory.size() - 1).getContent());
                    }
                }
            }
        }

        for (DocumentDto item : dtos) {
            if (item.getType() == null) continue;
            item.setReason(reasonLast.get(item.getType()));
            if (item.getCount() != 1) item.setCount(max);
        }

        return new PageImpl<>(dtos, pageable, docs.getTotalElements());
    }


    public Page<DocumentDto> historyFilterByRef(Long cid, String uid, String refType, String refId, String createBy, Pageable pageable) {
        Page<Document> docs;
        if (Objects.equals(refType, BiddingPackage.class.getSimpleName())) {
            List<String> ids = estimateAppraisalIdsByBiddingPackageCode(refId);
            if (ids.isEmpty()) {
                docs = repository.findByBiddingPackageCodeAndStatus(refId, Constants.ENTITY_ACTIVE, pageable);
            } else {
                // lấy thêm file từ thẩm định dự toán
                docs = repository.findByBiddingPackageCodeAndEstimatedAndStatus(refId, ids, Constants.ENTITY_ACTIVE, pageable);
            }
        } else {
            // loại đi các file do nhà thầu up lên nếu hiển thị trong admin hoặc chỉ hiển thị portal
            Set<String> docTypeSubmitPortal = new HashSet<>(Arrays.asList(
//                    "DOC_TYPE_ADDITIONAL_ATTEND_BIDDING_DOCUMENTARY",
                    "DOC_TYPE_ATTEND_BIDDING_DOCUMENTARY",
                    "DOC_TYPE_TECHNICAL_ATTEND_BIDDING_DOCUMENTARY",
                    "DOC_TYPE_FINANCIAL_ATTEND_BIDDING_DOCUMENTARY"));

            docs = repository.findByRefTypeAndRefIdAndStatusAll(refType, refId, createBy, Set.of(Constants.ENTITY_ACTIVE, Constants.STATE_COMPLETED), docTypeSubmitPortal, pageable);
        }
        List<DocumentDto> dtos = MapperUtils.map(docs.getContent(), DocumentDto.class);
        List<DocumentDto> result = new ArrayList<>();
        Set<String> documentTypes = new HashSet<>();
        Map<String, Integer> documentTypesCount = new HashMap<>();
        Map<String, DocumentDto> documentTypesCurrent = new HashMap<>();
        Map<String, String> documentTypesDate = new HashMap<>();
        for (DocumentDto item : dtos) {
            documentTypes.add(item.getType());
            String key = item.getType().concat(item.getCreateBy()).concat(refId);
            Integer count = getUploadDocument(cid, uid, key, "PORTAL");
            documentTypesCount.put(item.getType(), count - 1);
            if (item.getStatus() == 1) {
                documentTypesCurrent.put(item.getType(), item);
            }
        }
        Map<String, Integer> documentTypesCountMock = new HashMap<>(documentTypesCount);

        for (String i : documentTypesCountMock.keySet()) {
            documentTypesCountMock.put(i, 1);
        }

        for (DocumentDto item : dtos) {
            for (String i : documentTypesCountMock.keySet()) {
                int count = documentTypesCountMock.get(i);

                if (item.getType().equals(i)) {
                    documentTypesDate.put(i + count, item.getCreateDate());
                    count++;
                }

                documentTypesCountMock.put(i, count);
            }
        }

        for (String item : documentTypes) {
            String key = item.concat(createBy).concat(refId);
            DocumentDto documentDto = new DocumentDto();
            documentDto.setType(item);
            List<HistoryDocumentDto> histoties = new ArrayList<>();
            for (int i = 0; i <= documentTypesCount.get(item); i++) {

                List<StateHistory> stateHistory = stateHistoryRepository.findByCompanyIdAndRefTypeAndRefIdOrderByCreateDateDesc(
                        cid, Document.class.getSimpleName(), createBy.concat(refId).concat(item).concat(String.valueOf(i + 1)));
                if (stateHistory.size() > 0) {
                    for (StateHistory history : stateHistory) {
                        HistoryDocumentDto dto = new HistoryDocumentDto();
                        dto.setReason(history.getContent());
                        dto.setCreateDate(documentTypesDate.get(item + (i + 1)));
                        dto.setRecallDate(history.getModifiedDate());
                        dto.setNumber(i + 1);
                        histoties.add(dto);
                    }
                }
            }
            DocumentDto current = documentTypesCurrent.get(item);
            HistoryDocumentDto currentDto = new HistoryDocumentDto();
            currentDto.setCreateDate(current.getCreateDate());
            currentDto.setNumber(documentTypesCount.get(item) + 1);
            histoties.add(currentDto);

            documentDto.setHistory(histoties);
            result.add(documentDto);
        }

        return new PageImpl<>(result, pageable, result.size());
    }

    public Page<DocumentDto> filterSignedByRef(String refType, String refId, String contentType, String contentId, Pageable pageable) {
        Page<Document> docs;
        if (Objects.equals(refType, BiddingPackage.class.getSimpleName())) {
            List<String> ids = estimateAppraisalIdsByBiddingPackageCode(refId);

            if (ids.isEmpty()) {
                docs = repository.findSignedByBiddingPackageCodeAndStatus(refId, contentType, contentId, Constants.ENTITY_ACTIVE, pageable);

            } else {
                // lấy thêm file từ thẩm định dự toán
                docs = repository.findSignedByBiddingPackageCodeAndEstimatedAndStatus(refId, ids, contentType, contentId, Constants.ENTITY_ACTIVE, pageable);
            }

        } else if (Objects.equals(refType, BiddingPackageLetter.class.getSimpleName())) {
            BiddingPackageLetter biddingPackageLetter = biddingPackageLetterRepository.findById(Long.parseLong(refId))
                    .orElseThrow(() -> new BusinessException(BusinessCode.not_found));

            docs = repository.findByBiddingPackageCodeAndStatusForPortal2(biddingPackageLetter.getBiddingPackageCode(), refType, refId, contentType, contentId, Constants.ENTITY_ACTIVE, pageable);

        } else {
            docs = repository.findSignedByRefTypeAndRefIdAndStatus(refType, refId, contentType, contentId, Constants.ENTITY_ACTIVE, pageable);

        }

        List<DocumentDto> dtos = MapperUtils.map(docs.getContent(), DocumentDto.class);
        return new PageImpl<>(dtos, pageable, docs.getTotalElements());
    }

    @Transactional
    public void mergeDocument(List<DocumentCreateCommand> createCommands) {
        DocumentCreateCommand firstCreateCommand = createCommands.get(0);
//        delete old documents
        deleteDocument(firstCreateCommand.getContentType(), firstCreateCommand.getRefId(), firstCreateCommand.getRefType());

        List<Document> documents = createCommands.stream().map(command -> Document.builder()
                        .companyId(command.getCompanyId())
                        .application(command.getApplication())
                        .name(command.getName())
                        .contentType(command.getContentType())
                        .contentId(command.getContentId())
                        .refId(command.getRefId())
                        .refType(command.getRefType())
                        .build())
                .collect(Collectors.toList());
        repository.saveAll(documents);
    }

    private void deleteDocument(String contentType, String refId, String refType) {
        List<Document> documents = repository.findByRefTypeAndRefIdAndContentType(refType, refId, contentType);
        if (documents.size() > 0) {
            repository.deleteAll(documents);
        }
    }

    private void updateRefState(Long companyId, String refType, String refId, EOStateEnum state, String reason,
                                List<Document> docs, ReceiveEOfficeCommand documentAction, RequestHistory requestHistory) {
        try {
            // chủ trương & tổ triển khai
            // PolicyAndDeploy
            if (Objects.equals(refType, PolicyAndDeploy.class.getSimpleName())) {
                StaticContextAccessor.getBean(PolicyAndDeployService.class).handleEOffice(companyId, Long.valueOf(refId), state, reason);
            }
            // VendorSelectionPlan
            else if (Objects.equals(refType, VendorSelectionPlan.class.getSimpleName())) {
                StaticContextAccessor.getBean(VendorSelectionPlanService.class).handleEOffice(companyId, Long.valueOf(refId), state, reason, documentAction);
            }
            // AppraisalBiddingDocument
            else if (Objects.equals(refType, AppraisalBiddingDocument.class.getSimpleName())) {
                StaticContextAccessor.getBean(AppraisalBiddingDocumentService.class).handleEOffice(companyId, Long.valueOf(refId), state, reason);
            }
            // EstimateAppraisal
            else if (Objects.equals(refType, EstimateAppraisal.class.getSimpleName())) {
                StaticContextAccessor.getBean(EstimateAppraisalService.class).handleEOffice(companyId, Long.valueOf(refId), state, reason);
            }
            // BiddingPackageLetter
            else if (Objects.equals(refType, BiddingPackageLetter.class.getSimpleName())) {
                StaticContextAccessor.getBean(BiddingPackageLetterService.class).handleEOffice(companyId, Long.valueOf(refId), state, reason);
            }
            // RequestForQuotation
            else if (Objects.equals(refType, RequestForQuotation.class.getSimpleName())) {
                StaticContextAccessor.getBean(RequestForQuotationService.class).handleEOffice(companyId, Long.valueOf(refId), state, reason);
            }
            // BiddingDocument
            else if (Objects.equals(refType, BiddingDocument.class.getSimpleName())) {
                StaticContextAccessor.getBean(BiddingDocumentService.class).handleEOffice(companyId, Long.valueOf(refId), state, reason);
            }
            // BidsOpenReport
            else if (Objects.equals(refType, BidsOpenReport.class.getSimpleName())) {
//                StaticContextAccessor.getBean(BidsOpenReportService.class).handleEOffice(companyId, refId, state, reason);
            }
            // BiddingPackage
            else if (Objects.equals(refType, BiddingPackage.class.getSimpleName())) {

                HashMap<String, Set<String>> refObjects = new HashMap<>();
                for (Document item : docs) {
                    if (item.getType().equals(DocumentTypeEnum.DOC_TYPE_ADDITIONAL_ATTEND_BIDDING_DOCUMENTARY.getValue()))
                        continue;
                    if (!Objects.equals(item.getState(), EOStateEnum.APPROVED.getValue())) {

                        if (item.getRefType().equals(BiddingPackage.class.getSimpleName())
                                && item.getRefId().equals(refId)) continue;

                        if (refObjects.containsKey(item.getRefType())) {
                            Set<String> ids = refObjects.get(item.getRefType());
                            ids.add(item.getRefId());
                            refObjects.put(item.getRefType(), ids);
                        } else {
                            Set<String> ids = new HashSet<>();
                            ids.add(item.getRefId());
                            refObjects.put(item.getRefType(), ids);
                        }
                    }
                }
                ;

                // vòng loop
                for (String _refType : refObjects.keySet()) {
                    for (String item : refObjects.get(_refType)) {
                        updateRefState(companyId, _refType, item, state, docs, documentAction, requestHistory);
                    }
                }
            }
            // BiddingPackage QA
            else if (List.of("BiddingPackageQA_HSDT", "BiddingPackageQA").contains(refType)) {
                StaticContextAccessor.getBean(ClarifyBiddingDocumentService.class).handleEOffice(companyId, Long.valueOf(refId), state, reason, docs, documentAction);
            }
            // BiddingPackage
            else if (Objects.equals(refType, BidOpenRequestReport.class.getSimpleName())) {
//                StaticContextAccessor.getBean(BoRequestReportService.class).handleEOffice(companyId, refId, state, reason);
            }
            // BiddingReport
            else if (Objects.equals(refType, BiddingReport.class.getSimpleName())) {
//                StaticContextAccessor.getBean(BiddingReportService.class).handleEOffice(companyId, refId, state, reason);
            }
            // BiddingDecisionNote
            else if (Objects.equals(refType, BiddingDecisionNote.class.getSimpleName())) {
                StaticContextAccessor.getBean(BiddingDecisionNoteService.class).handleEOffice(companyId, Long.valueOf(refId), state, reason);
            }
            // NegotiationContractReport
            else if (Objects.equals(refType, NegotiationContractReport.class.getSimpleName())) {
//                StaticContextAccessor.getBean(NegotiationContractReportService.class).handleEOffice(companyId, refId, state, reason, requestHistory.getType());
            }
            // DocumentAppraisalReport
            else if (Objects.equals(refType, DocumentAppraisalReport.class.getSimpleName())) {
//                StaticContextAccessor.getBean(DocumentAppraisalReportService.class).handleEOffice(companyId, refId, state, reason);
            }
            // EvaluationDocument
            else if (Objects.equals(refType, EvaluationDocument.class.getSimpleName())) {
                StaticContextAccessor.getBean(EvaluationDocumentService.class).handleEOffice(companyId, refId, state, reason);
            }
            // EvaluationDocument
            else if (Objects.equals(refType, HandleSituationLetter.class.getSimpleName())) {
                StaticContextAccessor.getBean(HandleSituationLetterService.class).handleEOffice(companyId, Long.valueOf(refId), state, reason);
            }
            // SingleContract
            else if (Objects.equals(refType, SingleContract.class.getSimpleName())) {
                StaticContextAccessor.getBean(SingleContractService.class).handleEOffice(companyId, Long.valueOf(refId), state, reason, documentAction, requestHistory.getType());
            }
            // BiddingPackageApproval
            else if (Objects.equals(refType, BiddingPackageApproval.class.getSimpleName())) {
                StaticContextAccessor.getBean(BiddingPackageApprovalService.class).handleEOffice(companyId, Long.valueOf(refId), state, reason);
            }
            // AdjustInvitationDocument
            else if (Objects.equals(refType, AdjustInvitationDocument.class.getSimpleName())) {
                StaticContextAccessor.getBean(AdjustInvitationDocumentService.class).handleEOffice(companyId, Long.valueOf(refId), state, reason);
            }
            // no thing
            else {
                throw new BusinessException(BusinessCode.refType_not_found);
            }
        } catch (Exception ex) {
            log.error(String.valueOf(ex));
        }
    }

    private Boolean validateVendorSelectionPlanByState(Long id, List<String> states) {
        VendorSelectionPlan vendorSelectionPlan = StaticContextAccessor.getBean(VendorSelectionPlanRepository.class).findById(id)
                .orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        if (!states.contains(vendorSelectionPlan.getState())) {
            throw new BusinessException(ValidationCode.vendor_selection_plan_has_confirmed_or_approved);
        }
        return true;
    }

    private Boolean checkExistDocument(String refType, List<Document> documents) {
        for (Document doc : documents) {
            if (Objects.equals(doc.getRefType(), refType)) {
                if (refType.equals(VendorSelectionPlan.class.getSimpleName())) {
                    // check state of
                    if (!doc.getState().equals(EOStateEnum.APPROVED.getValue())) {
                        validateVendorSelectionPlanByState(Long.valueOf(doc.getRefId()), List.of(
                                VspStateEnum.CONFIRMED.getValue(),
                                VspStateEnum.APPROVED.getValue()));
                    }
                }

                return true;
            }
        }
        return false;
    }

    private Boolean checkExistDocument(String refType, String type, List<Document> documents) {
        for (Document doc : documents) {
            if (Objects.equals(doc.getRefType(), refType) && Objects.equals(doc.getType(), type)) {
                return true;
            }
        }
        return false;
    }

    private void validateContractSign(Long companyId, String uid, List<Document> documents) {
        Set<String> refTypes = new HashSet<String>(
                Arrays.asList(
                        NegotiationContractReport.class.getSimpleName(),
                        BiddingReport.class.getSimpleName(),
                        BiddingPackageApproval.class.getSimpleName(),
                        SingleContract.class.getSimpleName()));
        documents.forEach(doc -> {
            if (doc.getState().equals(DocumentStatusEnum.SIGNING.getValue()) && refTypes.contains(doc.getRefType())) {
                // nếu thuộc 1 trong các mục trên, sẽ cần
            }
        });
    }

    private void validateBeforSign(Long companyId, String uid, String refType, String refId, List<Document> documents) {
        // plan to select the vendor need both statement and decide documents
        if (Objects.equals(refType, VendorSelectionPlan.class.getSimpleName())) {
            // @@@TODO: need to add condition for Hồ Sơ Mời Thầu
            Set<String> conditions = new HashSet<String>(Arrays.asList(
                    DocumentTypeEnum.DOC_TYPE_STATEMENT.name(),
                    DocumentTypeEnum.DOC_TYPE_DECIDE.name()));

            documents.forEach(doc -> {
                if (Objects.equals(doc.getState(), DocumentStatusEnum.SIGNING.getValue())) {
                    conditions.remove(doc.getType());
                }
            });
            if (conditions.size() > 0)
                throw new BusinessException(ValidationCode.vendor_selection_plan_must_statement_and_decide);

        } else if (Objects.equals(refType, BiddingPackage.class.getSimpleName())) {
            /*
                1. Điều kiện trình ký với hình thức đấu thầu rộng rãi - Trạng thái gói thầu: Kế hoạch LCNT. - Gói thầu có hình thức LCNT "Đấu thầu rộng rãi trong nước", "Đấu thầu rộng rãi quốc tế". - Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT, HSMT, báo cáo thẩm định HSMT (đã ký, nếu có), Báo cáo thẩm định dự toán (đã ký, nếu có).
                2. Điều kiện trình ký với hình thức đấu thầu hạn chế - Trạng thái gói thầu: Kế hoạch LCNT. - Gói thầu có hình thức LCNT "Đấu thầu hạn chế trong nước", "Đấu thầu hạn chế quốc tế". - Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT, HSMT, báo cáo thẩm định HSMT (đã ký, nếu có), Báo cáo thẩm định dự toán (đã ký, nếu có).
                3. Điều kiện trình ký với hình thức Chào hàng cạnh tranh thông thường - Trạng thái gói thầu: Kế hoạch LCNT. - Gói thầu có hình thức LCNT "Chào hàng cạnh tranh trong nước", "Chào hàng cạnh tranh quốc tế". - Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT, HSYC
                4. Điều kiện trình ký với hình thức Chào hàng cạnh tranh rút gọn - Trạng thái gói thầu: Kế hoạch LCNT. - Gói thầu có hình thức LCNT "Chào hàng cạnh tranh rút gọn trong nước", "Chào hàng cạnh tranh rút gọn quốc tế". - Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT, HSYC.
                5. Điều kiện trìnhg ký với hình thức Mua sắm trực tiếp, Đàm phán trực tiếp, Ký HĐ theo TTK - Trạng thái gói thầu: Kế hoạch LCNT.- Gói thầu có hình thức LCNT "Đàm phán trực tiếp", "Mua sắm trực tiếp", "Ký hợp đồng theo thỏa thuận khung". - Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT.
                6. Điều kiện trình ký với hình thức chỉ định NCC- Trạng thái gói thầu: Kế hoạch LCNT. - Gói thầu có hình thức LCNT "Chỉ định nhà thầu trong nước", "Chỉ định nhà thầu quốc tế". - Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT, HSYC, Báo cáo thẩm định dự toán (đã ký, nếu có) *Nếu gói thầu có chứa đơn hàng thượng khẩn thì không cần làm HSYC
                7. Điều kiện trình ký với hình thức gia hạn HĐ - Trạng thái gói thầu: Kế hoạch LCNT. - Gói thầu có hình thức LCNT "Gia hạn bổ sung hợp đồng". - Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT, Báo cáo thẩm định dự toán (đã ký, nếu có).
             */
            BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndStatus(refId.toString(), Constants.ENTITY_ACTIVE).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
            // gói thầu có đơn hàng > 5 tỉ
            Boolean hasPrOverPriceCeiling = StaticContextAccessor.getBean(BiddingPackageService.class).hasPrOverPriceCeiling(
                    companyId, uid, biddingPackage.getCode());

            if (Arrays.asList(
                    BiddingTypeEnum.DOMESTIC_OPEN_BIDDING.name()
//                    BiddingTypeEnum.INTERNATIONAL_OPEN_BIDDING.name()
            ).contains(biddingPackage.getBiddingType())) {
                // KH LCNT, HSMT, báo cáo thẩm định HSMT (đã ký, nếu có), Báo cáo thẩm định dự toán (đã ký, nếu có).
                if (hasPrOverPriceCeiling) {
                    if (!checkExistDocument(EstimateAppraisal.class.getSimpleName(), documents)) {
                        throw new BusinessException(ValidationCode.pr_must_estimation_appraisal);
                    }
                }
                if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents) ||
                        !checkExistDocument(BiddingDocument.class.getSimpleName(), documents)
                ) {
                    throw new BusinessException(ValidationCode.dose_not_vendor_selection_plan_or_bidding_document);
                }

            } else if (Arrays.asList(
//                    BiddingTypeEnum.DOMESTIC_LIMITED_BIDDING.name(),
//                    BiddingTypeEnum.INTERNATIONAL_LIMITED_BIDDING.name()
            ).contains(biddingPackage.getBiddingType())) {
                // KH LCNT, HSMT, báo cáo thẩm định HSMT (đã ký, nếu có), Báo cáo thẩm định dự toán (đã ký, nếu có).
                if (hasPrOverPriceCeiling) {
                    if (!checkExistDocument(EstimateAppraisal.class.getSimpleName(), documents)) {
                        throw new BusinessException(ValidationCode.pr_must_estimation_appraisal);
                    }
                }
                if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents) ||
                        !checkExistDocument(BiddingDocument.class.getSimpleName(), documents) ||
                        !checkExistDocument(BiddingPackageLetter.class.getSimpleName(), documents)
                ) {
                    throw new BusinessException(ValidationCode.dose_not_vendor_selection_plan_or_bidding_document_or_bidding_letter);
                }

            } else if (Arrays.asList(
//                    BiddingTypeEnum.DOMESTIC_NORMAL_COMPETITIVE_OFFER.name(),
//                    BiddingTypeEnum.REGULAR_FOREIGN_COMPETITIVE_OFFER.name()
            ).contains(biddingPackage.getBiddingType())) {
                // Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT, HSYC
                if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents) ||
                        !checkExistDocument(BiddingDocument.class.getSimpleName(), documents)) {
                    throw new BusinessException(ValidationCode.dose_not_vendor_selection_plan_or_bidding_document);
                }

            } else if (Arrays.asList(
                    BiddingTypeEnum.DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER.name()
//                    BiddingTypeEnum.INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER.name()
            ).contains(biddingPackage.getBiddingType())) {
                // Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT, HSYC
                if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents) ||
                        !checkExistDocument(BiddingDocument.class.getSimpleName(), documents) ||
                        !checkExistDocument(BiddingPackageLetter.class.getSimpleName(), documents)
                ) {
                    throw new BusinessException(ValidationCode.dose_not_vendor_selection_plan_or_bidding_document_or_bidding_letter);
                }

            } else if (Arrays.asList(
//                    BiddingTypeEnum.DIRECT_PURCHASE.name(),
//                    BiddingTypeEnum.DIRECT_NEGOTIATE.name(),
//                    BiddingTypeEnum.SIGN_CONTRACT_UNDER_FRAMEWORK_AGREEMENT.name()
            ).contains(biddingPackage.getBiddingType())) {
                // Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT.
                if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents)) {
                    throw new BusinessException(ValidationCode.dose_not_vendor_selection_plan);
                }

            } else if (Arrays.asList(
                    BiddingTypeEnum.APPOINTING_DOMESTIC_CONTRACTOR.name()
//                    BiddingTypeEnum.APPOINTING_FOREIGN_CONTRACTOR.name()
            ).contains(biddingPackage.getBiddingType())) {
                // Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT, HSYC, Báo cáo thẩm định dự toán (đã ký, nếu có)
                if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents)) {
                    throw new BusinessException(ValidationCode.dose_not_vendor_selection_plan);
                }

                if (hasPrOverPriceCeiling) {
                    if (!checkExistDocument(EstimateAppraisal.class.getSimpleName(), documents)) {
                        throw new BusinessException(ValidationCode.pr_must_estimation_appraisal);
                    }
                }

                Boolean hasPrUrgent = StaticContextAccessor.getBean(BiddingPackageService.class).hasPrByPriority(
                        companyId, uid, biddingPackage.getCode(), List.of(PurchaseRequisitionPriorityEnum.URGENT.getValue()));

                if (hasPrUrgent) {
                    if (!checkExistDocument(BiddingDocument.class.getSimpleName(), documents)) {
                        throw new BusinessException(ValidationCode.pr_urgent_dose_not_bidding_document);
                    }
                }

            } else if (Objects.equals("",
//                    BiddingTypeEnum.EXTENSION_AND_ADDITIONAL_CONTRACT.name(),
                    biddingPackage.getBiddingType())) {
                // Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT, Báo cáo thẩm định dự toán (đã ký, nếu có).
                if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents) ||
                        !(hasPrOverPriceCeiling && checkExistDocument(EstimateAppraisal.class.getSimpleName(), documents))
                ) {
//                    throw new BusinessException(ValidationCode.dose_not_vendor_selection_plan_or_pr_must_estimate_appraisal);
                    if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents)) {
                        throw new BusinessException(ValidationCode.dose_not_vendor_selection_plan);
                    }

                    if (hasPrOverPriceCeiling) {
                        if (!checkExistDocument(EstimateAppraisal.class.getSimpleName(), documents)) {
                            throw new BusinessException(ValidationCode.pr_must_estimation_appraisal);
                        }
                    }
                }

            } else if (Objects.equals(
//                    BiddingTypeEnum.COMPARE_COMPETITIVE_QUOTE.name()
                    ""
                    , biddingPackage.getBiddingType())) {
                /*if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents) ||
                        !checkExistDocument(NegotiationContractReport.class.getSimpleName(), documents)
                ) {
                    throw new BusinessException(ValidationCode.dose_not_vendor_selection_plan_or_negotiation_contract_report);
                }*/

            } else {
                //throw new BusinessException(BusinessCode.not_enough_document_type);
                // DIRECT_NEGOTIATE_LESS_50 --> Đàm phán trực tiếp dưới 50tr
            }

            // validate hợp đồng
            validateContractSign(companyId, uid, documents);
        }
    }

    private void updateRefState(Long companyId, String refType, String refId, EOStateEnum state, List<Document> docs
            , ReceiveEOfficeCommand documentAction, RequestHistory requestHistory) {
        this.updateRefState(companyId, refType, refId, state, null, docs, documentAction, requestHistory);
    }

    private void updateDocumentState(List<Document> docs, EOStateEnum state, ReceiveEOfficeCommand documentAction, RequestHistory requestHistory) {
        String playload;
        try {
            ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
            playload = ow.writeValueAsString(documentAction);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            playload = null;
        }

        String finalPlayload = playload;

        docs.forEach(doc -> {
            doc.setPayload(finalPlayload);

            //nếu là trình ký nhà thầu, cập nhật trạng thái
            if (requestHistory.getType().equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
                if (!doc.getAgreeState().equals(EOStateEnum.APPROVED.getValue()))
                    doc.setAgreeState(state.getValue());
            } else {
                if (!doc.getState().equals(EOStateEnum.APPROVED.getValue()))
                    doc.setState(state.getValue());
            }

            // downfile --> không down ở sv này, do chỉ mở kết nối ở event.
            ReceiveEOfficeItemCommand file = documentAction.findFileById(doc.getId());
            if (file != null) {
                // nếu là trình ký nhà thầu, vẫn giữ file ở trạng thái cũ
                if (!requestHistory.getType().equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
                    doc.setRef(file.getFileUrl());
                }
                doc.setName(file.getFileName());

                // event to download
                if (state == EOStateEnum.APPROVED) {
                    if (StringFormat.isHttpOrHttpsUrl(file.getFileUrl())) {
                        applicationEventPublisher.publishEvent(new AsyncDownFileFromEOEvent(this, doc.getCompanyId(), 3, "downfromEO", file));
                    } else {
                        doc.setApprovalFileId(file.getFileUrl());
                    }
                }
            }

            if (state == EOStateEnum.APPROVED) {
                if (doc.getApprovedDate() == null) doc.setApprovedDate(documentAction.getCurrentStepDate());

                // @@@FIXME: sửa lại khi trình ký
                if (documentAction.getPromulgateNumber() != null && Objects.equals(file.getIsSign(), "TRUE")) {
//                if (documentAction.getPromulgateNumber() != null) {
                    if (doc.getCode() == null) doc.setCode(documentAction.getPromulgateNumber());
                    if (doc.getApprovedDate() == null) doc.setApprovedDate(documentAction.getApprovedDate());
                }

                if (doc.getCode() != null && !Objects.equals(doc.getCreatedMasterData(), "TRUE")) {
                    // Tạo số quyết định trong bảng Decision trong master data, gắn với refType, refId
                    DecideCreateDto dto = DecideCreateDto.builder()
                            .ebiddingType(doc.getType()) // loại quyết định hoặc công văn
                            .number(doc.getCode())
                            .releaseDate(doc.getApprovedDate())
                            .releaseOffice(doc.getAuthorLevel()) // cấp thẩm quyền
                            .description(requestHistory.getTitle()) // or getContent
                            .effectDate(doc.getApprovedDate())
                            .refType(doc.getRefType())
                            .refId(doc.getRefId())
                            .biddingPackageCode(requestHistory.getBiddingPackageCode())
                            .filterOption(requestHistory.getFilterOption())
                            .letterType(doc.getType())
                            .refOption(requestHistory.getRefOption())
                            .build();

                    applicationEventPublisher.publishEvent(new AsyncCreateDecisionEvent(this, doc.getCompanyId(), 0, "CREATE_DECISION", dto));

                    doc.setCreatedMasterData("TRUE");
                }
            }

            // nếu tài liệu đã phê duyệt và là tài liệu HSMT/HSYC, Làm rõ thì auto public
            if (doc.getState().equals(EOStateEnum.APPROVED.getValue())
                    && Arrays.asList("BiddingDocument", "BiddingPackageQA").contains(doc.getRefType())) {
                if (Arrays.asList(
                        DocumentTypeEnum.DOC_TYPE_BRIEF_TENDER_OFFER.name(),
                        DocumentTypeEnum.DOC_TYPE_REQUEST_DOCUMENTARY.name(),
                        DocumentTypeEnum.DOC_TYPE_DOCUMENTARY.name()
                ).contains(doc.getType())) {
                    doc.setIsPublic(1);
                }
            }
        });

        repository.saveAll(docs);
    }

    private void mockupApprove(Long companyId, String uid, String eoSession, String type, List<PushEOfficeItemCommand> pushFiles,
                               String promulgateNumber, Instant approvedDate) {
        ReceiveEOfficeCommand documentAction = ReceiveEOfficeCommand.builder()
                .documentNo(eoSession)
                .type(type)
                .approvedDate(approvedDate)
                .symbol(promulgateNumber)
                .promulgateNumber(promulgateNumber)
                .currentStepDate(approvedDate)
                .currentStepId("1")
                .currentStepName("SELF")
                .nextStepId(null)
                .nextStepName(null)
                .stepState(EOStateEnum.APPROVED.getValue())
                .reason(null)
                .status(EOStateEnum.APPROVED.getValue())
                .signSource(SignMethodEnum.SELF_APPROVE.getValue())
                .build();

        List<ReceiveEOfficeItemCommand> files = new ArrayList<>();
        pushFiles.forEach(file -> {
            if (file.getIsSign().equals("TRUE")) {
                files.add(MapperUtils.map(file, ReceiveEOfficeItemCommand.class));
            }
        });
        // ReceiveEOfficeItemCommand
        documentAction.setFiles(files);

        applicationEventPublisher.publishEvent(new AsyncSelfSignOffEvent(this, companyId, 0, "selfSignOff", documentAction));
    }

    public Map<String, Object> syncStateDocument(Long cid, String uid, String id) throws ParseException {
        Optional<Document> documentOptional = repository.findById(id);
        Document document = new Document();
        if (documentOptional.isEmpty()) {
            throw new BusinessException(ValidationCode.document_not_found);
        } else {
            document = documentOptional.get();
        }


        if (document.getDocumentId() == null) {
            return null;
        }

        Map<String, Object> documentManagement = dispatchService.getDetailDocument(cid, uid, document.getDocumentId());
        if (documentManagement == null) {
            throw new BusinessException(ValidationCode.document_not_found);
        }
        List<AttachmentActionResponse> attachmentActionResponses = dispatchService
                .getListAttachByDocumentId(cid, uid, document.getDocumentId());

        // Kiểm tra xem lần phê duyệt trước là trả lại hoặc thu hồi không, để lấy thông tin
        RequestHistory oldRequestHistory = requestHistoryRepository.findTopByCompanyIdAndRefTypeAndRefIdAndTypeAndStateNotInOrderByCreateDateDesc(
                cid, document.getRefType(), document.getRefId(), document.getState(),
                List.of(RequestHistoryStateEnum.ERROR.getValue(), RequestHistoryStateEnum.IN_PROGRESS.getValue()));


        String eoSession = StringGeneratorUtils.getUUID();
        // luôn lấy session đầu tiên ở phần ref
        String pushEoSession = eoSession;
        if (oldRequestHistory != null) {
            if (List.of(
                    RequestHistoryStateEnum.RETURNED.getValue(), RequestHistoryStateEnum.COMPLETED.getValue(),
                    RequestHistoryStateEnum.DRAFT.getValue()).contains(oldRequestHistory.getState())
                    && oldRequestHistory.getRequester().equals(uid)
            ) {
                pushEoSession = oldRequestHistory.getRefSession() == null ? oldRequestHistory.getId() : oldRequestHistory.getRefSession();
            }
        }

        String stateRequest = documentManagement.get("status") == null ? null : documentManagement.get("status").toString();
        AttachmentActionResponse attachmentActionResponse = new AttachmentActionResponse();
        if (!attachmentActionResponses.isEmpty()) {
            attachmentActionResponse = attachmentActionResponses.get(0);
            document.setTitleName(attachmentActionResponse.getName());
        }
        if (documentManagement.get("status") != null) {
            Integer status = (Integer) documentManagement.get("status");
            if (status.equals(DocumentStateEnum.INIT.getValue())) {
                document.setState(EOStateEnum.SIGNING.getValue());
                stateRequest = DocumentStateEnum.INIT.getValue().toString();
            } else if (status.equals(DocumentStateEnum.PENDING.getValue())) {
                document.setState(EOStateEnum.SIGNING.getValue());
                stateRequest = DocumentStateEnum.PENDING.getValue().toString();

            } else if (status.equals(DocumentStateEnum.APPROVED.getValue())) {
                document.setState(EOStateEnum.APPROVED.getValue());
                stateRequest = DocumentStateEnum.APPROVED.getValue().toString();
                if (!attachmentActionResponses.isEmpty()) {
                    document.setApprovalFileId(attachmentActionResponse.getFileId());
                }
                // Tạo số quyết định trong bảng Decision trong master data, gắn với refType, refId
                if (documentManagement.get("documentNumber") != null) {
                    DecideCreateDto dto = DecideCreateDto.builder()
                            .ebiddingType(document.getType()) // loại quyết định hoặc công văn
                            .number(documentManagement.get("documentNumber") == null ? null : documentManagement.get("documentNumber").toString())
                            .releaseDate(document.getApprovedDate())
                            .releaseOffice(document.getAuthorLevel()) // cấp thẩm quyền
                            .description(documentManagement.get("summary") != null ? documentManagement.get("summary").toString() : document.getNotes()) // or getContent
                            .effectDate(document.getApprovedDate())
                            .refType(document.getRefType())
                            .refId(document.getRefId())
                            .biddingPackageCode(document.getBiddingPackageCode())
//                        .filterOption(requestHistory.getFilterOption())
                            .letterType(document.getType())
//                        .refOption(requestHistory.getRefOption())
                            .build();

                    applicationEventPublisher.publishEvent(new AsyncCreateDecisionEvent(this, document.getCompanyId(), 0, "CREATE_DECISION", dto));
                }
            } else if (status.equals(DocumentStateEnum.CANCEL.getValue())) {
                document.setState(EOStateEnum.REJECTED.getValue());
                stateRequest = DocumentStateEnum.CANCEL.getValue().toString();
            } else if (status.equals(DocumentStateEnum.RETURNED.getValue())) {
                document.setState(EOStateEnum.RETURNED.getValue());
                stateRequest = DocumentStateEnum.RETURNED.getValue().toString();
            } else if (status.equals(DocumentStateEnum.REJECTED.getValue())) {
                document.setState(EOStateEnum.REJECTED.getValue());
                stateRequest = DocumentStateEnum.REJECTED.getValue().toString();
            } else if (status.equals(DocumentStateEnum.DELETE.getValue())) {
                document.setState(EOStateEnum.DELETE.getValue());
                stateRequest = DocumentStateEnum.DELETE.getValue().toString();
            } else if (status.equals(DocumentStateEnum.PUBLISH.getValue())) {
                document.setState(EOStateEnum.PUBLISH.getValue());
                stateRequest = DocumentStateEnum.PUBLISH.getValue().toString();
            } else if (status.equals(DocumentStateEnum.RECALL.getValue())) {
                document.setState(EOStateEnum.RECALL.getValue());
                stateRequest = DocumentStateEnum.RECALL.getValue().toString();
            }

            RequestHistory requestHistory = RequestHistory.builder()
                    .id(eoSession)
                    .companyId(cid)
                    .requester(uid)
                    .refId(document.getRefId())
                    .refType(document.getRefType())
                    .authorLevel(String.valueOf("ADMIN")) // cấp thẩm quyền
                    .biddingPackageCode(String.valueOf(document.getBiddingPackageCode())) // mã gói thầu
                    .title("Cập nhật trạng thái tài liệu " + document.getName())
                    .content("Trạng thái tài liệu " + document.getName() + " đã được cập nhật:" + documentManagement.get("status"))
                    .type(document.getRefType())
                    .state(stateRequest)
                    .filterOption(documentManagement.get("filterOption") == null ? null : documentManagement.get("filterOption").toString())
                    .requestContent(JsonObject.mapFrom(documentManagement).toString())
                    .refOption(documentManagement.get("refOption") == null ? null : documentManagement.get("refOption").toString())
                    .signMethod(documentManagement.get("signMethod") == null ? null : documentManagement.get("signMethod").toString())
                    .refSession(!Objects.equals(pushEoSession, eoSession) ? pushEoSession : null)
                    .build();
            requestHistory = requestHistoryRepository.save(requestHistory);

            updateRefState(cid, document.getRefType(), document.getRefId().toString(), EOStateEnum.SIGNING,
                    List.of(document), null, requestHistory);

            String issuingDateString = documentManagement.get("issuingDate") == null ? null : documentManagement.get("issuingDate").toString();
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            Instant issuingDate = issuingDateString != null
                    ? LocalDate.parse(
                            issuingDateString,
                            DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    )
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    : Instant.now();
            document.setCode(documentManagement.get("documentNumber") == null ? null : documentManagement.get("documentNumber").toString());
            document.setApprovedDate(issuingDate);
            repository.saveAndFlush(document);
        }


        return documentManagement;
    }

    /**
     * Dựng payload tạo văn bản bên dispatch-service ({@code POST /document}).
     * Các trường bắt buộc FE không gửi (correspondenceLogCode, type, documentTypeCode) lấy từ cấu hình
     * system_config type = DISPATCH_CONFIG ({correspondenceLog, type, documentTypeMapper:[{code, docTypeCode}]}),
     * giống cách các màn trình ký khác trên FE đang làm. issuingDate mặc định = sendingDate.
     */
    @SuppressWarnings("unchecked")
    private PushDocumentManagementCommand buildDispatchCommand(Long cid, String uid, Map<String, Object> documentInfo,
                                                               PushDocumentManagementItemCommand pushFile,
                                                               DocumentItemCommand item) {
        String correspondenceLogCode = asText(documentInfo.get("correspondenceLogCode"));
        String documentTypeCode = asText(documentInfo.get("documentTypeCode"));
        String type = asText(documentInfo.get("type"));

        if (correspondenceLogCode == null || documentTypeCode == null || type == null) {
            Map<String, Object> dispatchConfig = Map.of();
            var configDto = StaticContextAccessor.getBean(SystemConfigService.class).getData(cid, uid, "DISPATCH_CONFIG");
            if (configDto != null && configDto.getContent() != null) {
                dispatchConfig = new ObjectMapper().convertValue(configDto.getContent(), Map.class);
            }
            if (correspondenceLogCode == null) correspondenceLogCode = asText(dispatchConfig.get("correspondenceLog"));
            if (type == null) type = asText(dispatchConfig.get("type"));
            if (documentTypeCode == null && dispatchConfig.get("documentTypeMapper") instanceof List<?> mappers) {
                documentTypeCode = mappers.stream()
                        .filter(Map.class::isInstance).map(m -> (Map<String, Object>) m)
                        .filter(m -> Objects.equals(asText(m.get("code")), item.getType()))
                        .map(m -> asText(m.get("docTypeCode")))
                        .filter(Objects::nonNull)
                        .findFirst().orElse(null);
            }
        }

        List<String> missing = new ArrayList<>();
        if (correspondenceLogCode == null) missing.add("sổ văn bản (correspondenceLog)");
        if (type == null) missing.add("loại văn bản đi/đến/nội bộ (type)");
        if (documentTypeCode == null) missing.add("loại văn bản cho loại tài liệu " + item.getType() + " (documentTypeMapper)");
        if (!missing.isEmpty()) {
            throw new BusinessException("Chưa cấu hình DISPATCH_CONFIG cho trình ký: thiếu " + String.join(", ", missing));
        }

        Instant sendingDate = parseDispatchDate(documentInfo.get("sendingDate"));
        if (sendingDate == null) sendingDate = Instant.now();
        Instant issuingDate = parseDispatchDate(documentInfo.get("issuingDate"));

        return PushDocumentManagementCommand.builder()
                .correspondenceLogCode(correspondenceLogCode)
                .documentName(documentInfo.get("documentName") != null ? documentInfo.get("documentName").toString() : "")
                .documentTypeCode(documentTypeCode)
                .documentNumber(asText(documentInfo.get("documentNumber")))
                .sendingDate(sendingDate)
                .issuingDate(issuingDate != null ? issuingDate : sendingDate)
                .type(type)
                .document(pushFile)
                .docId(item.getId())
                .build();
    }

    private static String asText(Object value) {
        if (value == null) return null;
        String s = value.toString().trim();
        return s.isEmpty() ? null : s;
    }

    /** Nhận "2026-11-19T16:21:19+0700", ISO-8601 (có/không offset) hoặc "yyyy-MM-dd". */
    private static Instant parseDispatchDate(Object value) {
        String s = asText(value);
        if (s == null) return null;
        try {
            return java.time.OffsetDateTime.parse(s, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss[.SSS]XX")).toInstant();
        } catch (Exception ignored) { }
        try {
            return java.time.OffsetDateTime.parse(s).toInstant();
        } catch (Exception ignored) { }
        try {
            return Instant.parse(s);
        } catch (Exception ignored) { }
        try {
            return java.time.LocalDate.parse(s.length() >= 10 ? s.substring(0, 10) : s)
                    .atStartOfDay(java.time.ZoneId.of("Asia/Ho_Chi_Minh")).toInstant();
        } catch (Exception ignored) { }
        return null;
    }

    public Map<String, Object> pushToDocumentSign(Long cid, String uid, String fileId, PushDocumentManagementCommand pushDocumentManagementCommand) throws ParseException {
        LOGGER.info("pushToDocumentSign: " + pushDocumentManagementCommand.toString());
        Map<String, Object> document = dispatchService.submitDocument(cid, uid, pushDocumentManagementCommand);
        try {
            if (document == null) {
                throw new BusinessException(ValidationCode.can_not_create_document);
            }

            PushDocumentManagementItemCommand itemCommand = pushDocumentManagementCommand.getDocument();

            AttachmentRequest attachmentRequest = new AttachmentRequest();
            attachmentRequest.setCompanyId(cid);
            attachmentRequest.setRequester(uid);
            // File của văn bản dispatch gắn theo dispatch-service/document/{id} (xem storage /v2/attachment/dispatch-service/document/{id}).
            // Response tạo văn bản của dispatch-service không còn trả "refType" → mặc định "document".
            attachmentRequest.setRefType(document.get("refType") == null ? "document" : document.get("refType").toString());
            attachmentRequest.setRefId(document.get("id").toString());
            attachmentRequest.setApplication("dispatch-service");
            FileRequestInfo fileRequestInfo = new FileRequestInfo();
            Map<String, Object> fileInfo = itemCommand.getFileInfo().get(0);
            fileRequestInfo.setAttachmentId(fileInfo.get("attachmentId") == null ? null : Long.valueOf(fileInfo.get("attachmentId").toString()));
            fileRequestInfo.setAction("create");
            fileRequestInfo.setName(fileInfo.get("name") == null ? null : fileInfo.get("name").toString());
            fileRequestInfo.setVersionNo(fileInfo.get("versionNo") == null ? null : fileInfo.get("versionNo").toString());
            fileRequestInfo.setDescription(fileInfo.get("description") == null ? null : fileInfo.get("description").toString());
            attachmentRequest.setFileInfo(List.of(fileRequestInfo));
            List<AttachmentResponse> res = attachmentShareApi.createFromFile(cid, uid, fileId, attachmentRequest);
            if (res.isEmpty()) {
                throw new BusinessException(ValidationCode.can_not_create_attachment);
            }
            AttachmentResponse file = res.get(0);
            Document updateDoc = repository.findById(pushDocumentManagementCommand.getDocId()).orElseThrow(() -> new BusinessException(ValidationCode.document_not_found));
            /*dispatchService.updateAttachmentById(cid, uid, file.getId(), updateDoc.getTitleName(),
                    file.getRefId(), file.getApplication(), file.getRefType());*/
            updateDoc.setContentId(file.getId().toString());
            updateDoc.setNotes(file.getFile().getId());
            updateDoc.setDocumentId((Long) document.get("id"));
            String issuingDateString = document.get("issuingDate") == null ? null : document.get("issuingDate").toString();
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            Instant issuingDate = issuingDateString != null ? formatter.parse(issuingDateString).toInstant() : Instant.now();
            updateDoc.setApprovedDate(issuingDate);
            repository.save(updateDoc);

            document.put("documentId", updateDoc.getDocumentId());
            document.put("statusCode", 1);
            return document;
        } catch (Exception ex) {
            LOGGER.error(ex.getMessage());
            document.put("statusCode", 0);
            return document;
        }

    }

    /**
     * send to Document Management
     *
     * @param documentAction
     * @return
     */
    public Document submitDocumentSign(Long cid, String uid, DocumentActionCommandV2 documentAction) {
        try {
            HashMap<String, String> result = new HashMap<>();

            if (documentAction.getDocument() == null) {
                throw new BusinessException(ValidationCode.document_not_found);
            }
            if (documentAction.getSignMethod() == null) documentAction.setSignMethod(SignMethodEnum.REMOTE.getValue());
            String requestType = documentAction.getRequestType() == null ? RequestHistoryTypeEnum.SIGN_EOFFICE.getValue() : documentAction.getRequestType();

            // check has not document to sign, raise error
            if (!documentAction.getDocument().getSignRequired()) {
                throw new BusinessException(ValidationCode.not_yet_choice_document_to_sign);
            }

            String eoSession = StringGeneratorUtils.getUUID();

            List<PushDocumentManagementItemCommand> files = new ArrayList<>();
            List<Document> documents = new ArrayList<>();
            List<Document> signRequiredDocuments = new ArrayList<>();
            AtomicReference<String> biddingPackageCode = new AtomicReference<>(documentAction.getBiddingPackageCode());
            AtomicReference<String> authorLevel = new AtomicReference<>(documentAction.getAuthorLevel());

            DocumentItemCommand item = documentAction.getDocument();

            Document doc;
            if (item.getId() != null) {
                doc = repository.findById(item.getId()).orElseThrow(() -> new BusinessException(ValidationCode.document_not_found));
            } else {
                doc = repository.findByRefTypeAndRefIdAndContentTypeAndContentIdAndTypeAndStatus(
                        documentAction.getRefType(), documentAction.getRefId().toString(), item.getContentType(), item.getContentId(),
                        item.getType(), Constants.ENTITY_ACTIVE).orElse(
                        Document.builder()
                                .companyId(cid)
                                .name(item.getName())
                                .refType(documentAction.getRefType())
                                .refId(documentAction.getRefId().toString())
                                .contentType(item.getContentType())
                                .contentId(item.getContentId())
                                .type(item.getType())
                                .build());
            }

            doc.setSession(eoSession);

            String isSign = "FALSE";
            // check extension of file
            String fileExtension = FilenameUtils.getExtension(doc.getName());
            if (fileExtension != null) fileExtension = fileExtension.toLowerCase();

            String docState = requestType.equals(RequestHistoryTypeEnum.SIGN_EOFFICE.getValue()) ? doc.getState() : doc.getAgreeState();

            if (item.getSignRequired() && !Objects.equals(docState, EOStateEnum.APPROVED.getValue())) {
                if (!fileExtension.equals("pdf"))
                    throw new BusinessException(BusinessCode.only_support_sign_with_file_type_is_pdf);

                if (requestType.equals(RequestHistoryTypeEnum.SIGN_EOFFICE.getValue())) {
                    doc.setState(DocumentStatusEnum.SIGNING.getValue());
                } else {
                    doc.setAgreeState(DocumentStatusEnum.SIGNING.getValue());
                }
                doc.setSignSource(requestType);
                isSign = "TRUE";
            }
            doc = repository.save(doc);
            documents.add(doc);

            if (isSign.equals("TRUE")) signRequiredDocuments.add(doc);

            // lấy thông tin
            if (doc.getBiddingPackageCode() != null && biddingPackageCode == null)
                biddingPackageCode.set(doc.getBiddingPackageCode());

            if (doc.getBiddingPackageCode() == null) doc.setBiddingPackageCode(String.valueOf(biddingPackageCode));

            // xử lý cho TH mà đã trình ký rồi
            String fileLink = doc.getApprovalFileId() == null ? item.getFileLink() : doc.getApprovalFileId();
            if (!StringFormat.isHttpOrHttpsUrl(item.getFileLink())) {
                if (!documentAction.getSignMethod().equals(SignMethodEnum.SELF_APPROVE.getValue())) {
                    fileLink = String.format("%s/file/preview/%s?cid=%d", storagePreviewPublicUrl, fileLink, cid);
                }
            }

            // Kiểm tra xem lần phê duyệt trước là trả lại hoặc thu hồi không, để lấy thông tin
            RequestHistory oldRequestHistory = requestHistoryRepository.findTopByCompanyIdAndRefTypeAndRefIdAndTypeAndStateNotInOrderByCreateDateDesc(
                    cid, documentAction.getRefType(), documentAction.getRefId(), requestType,
                    List.of(RequestHistoryStateEnum.ERROR.getValue(), RequestHistoryStateEnum.IN_PROGRESS.getValue()));

            // luôn lấy session đầu tiên ở phần ref
            String pushEoSession = eoSession;
            if (oldRequestHistory != null) {
                if (List.of(
                        RequestHistoryStateEnum.RETURNED.getValue(),
                        RequestHistoryStateEnum.DRAFT.getValue()).contains(oldRequestHistory.getState())
                        && oldRequestHistory.getRequester().equals(uid)
                ) {
                    pushEoSession = oldRequestHistory.getRefSession() == null ? oldRequestHistory.getId() : oldRequestHistory.getRefSession();
                }
            }

            Map<String, Object> documentItemInfo = (Map<String, Object>) documentAction.getDocumentInfo().get("item");
            PushDocumentManagementItemCommand pushFile = PushDocumentManagementItemCommand.builder()
                    .application(documentItemInfo.get("application") != null ? documentItemInfo.get("application").toString() : "")
                    .refType(documentItemInfo.get("refType") != null ? documentItemInfo.get("refType").toString() : "")
                    .refId(documentItemInfo.get("refId") != null ? (String) documentItemInfo.get("refId") : "")
                    .fileInfo(documentItemInfo.get("fileInfo") != null ? (List<Map<String, Object>>) documentItemInfo.get("fileInfo") : new ArrayList<>())
                    .build();

            Map<String, Object> documentInfo = documentAction.getDocumentInfo().get("document") != null
                    ? (Map<String, Object>) documentAction.getDocumentInfo().get("document") : new HashMap<>();

            PushDocumentManagementCommand pushDocumentManagementCommand =
                    buildDispatchCommand(cid, uid, documentInfo, pushFile, item);

            RequestHistory requestHistory = RequestHistory.builder()
                    .id(eoSession)
                    .companyId(cid)
                    .requester(uid)
                    .refId(documentAction.getRefId())
                    .refType(documentAction.getRefType())
                    .authorLevel(String.valueOf(authorLevel)) // cấp thẩm quyền
                    .biddingPackageCode(String.valueOf(biddingPackageCode)) // mã gói thầu
                    .title(documentAction.getTitle())
                    .content(documentAction.getContent())
                    .type(requestType)
                    .state(RequestHistoryStateEnum.IN_PROGRESS.getValue())
                    .filterOption(documentAction.getFilterOption())
                    .requestContent(JsonObject.mapFrom(pushDocumentManagementCommand).toString())
                    .refOption(documentAction.getRefOption())
                    .signMethod(documentAction.getSignMethod())
                    .refSession(!Objects.equals(pushEoSession, eoSession) ? pushEoSession : null)
                    .build();
            requestHistory = requestHistoryRepository.save(requestHistory);

            HashMap res;

            try {
                // Validate
                if (!requestHistory.getType().equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
//                    validateBeforSign(cid, uid, documentAction.getRefType(), documentAction.getRefId(), documents);
                }

//                if (documentAction.getSignMethod().equals(SignMethodEnum.SELF_APPROVE.getValue())) {
//                    res = (HashMap) pushToDocumentSign(cid, uid, doc.getNotes(), pushDocumentManagementCommand);
////                    res = new HashMap<>() {{
////                        put("statusCode", 1);
////                    }};
//                } else {
////                    res = eofficeService.postSigning(companyId, eOfficePushCommand);
//                    sleep(500);
//                    res = (HashMap) pushToDocumentSign(cid, uid, doc.getNotes(), pushDocumentManagementCommand);
////                    res = new HashMap<>() {{
////                        put("statusCode", 1);
////                    }};
//                }
                res = (HashMap) pushToDocumentSign(cid, uid, doc.getNotes(), pushDocumentManagementCommand);
            } catch (Exception ex) {
                requestHistory.setResponseContent(ex.getMessage());
                requestHistory.setState(RequestHistoryStateEnum.ERROR.getValue());
                requestHistoryRepository.save(requestHistory);

                updateDocumentState(signRequiredDocuments, EOStateEnum.DRAFT, ReceiveEOfficeCommand.builder().build(), requestHistory);

                throw new BusinessException(ex.getMessage());
            }

            if (!res.containsKey("statusCode")) {
                requestHistory.setResponseContent(res.toString());
                requestHistory.setState(RequestHistoryStateEnum.ERROR.getValue());
                requestHistoryRepository.save(requestHistory);

                updateDocumentState(signRequiredDocuments, EOStateEnum.DRAFT, ReceiveEOfficeCommand.builder().build(), requestHistory);

                throw new BusinessException(BusinessCode.signing_failed);
            }
            if ((Integer) res.get("statusCode") != 1) {
                requestHistory.setResponseContent(res.toString());
                requestHistory.setState(RequestHistoryStateEnum.ERROR.getValue());
                requestHistoryRepository.save(requestHistory);

                updateDocumentState(signRequiredDocuments, EOStateEnum.DRAFT, ReceiveEOfficeCommand.builder().build(), requestHistory);

                throw new BusinessException(BusinessCode.signing_failed);
            }

            updateRefState(cid, documentAction.getRefType(), documentAction.getRefId().toString(), EOStateEnum.SIGNING,
                    documents, null, requestHistory);

            // self approving
//            if (documentAction.getSignMethod().equals(SignMethodEnum.SELF_APPROVE.getValue())) {
//                // mockup approving
//                this.mockupApprove(cid, uid, pushEoSession, documentAction.getType(), files,
//                        documentAction.getPromulgateNumber(), documentAction.getApprovedDate());
//            }

            result.put("result", String.format("push to Document Management success [session=%s]", pushEoSession));

            Object documentId = res.get("documentId");
            if (documentId instanceof Long) {
                doc.setDocumentId((Long) documentId);
            } else {
                // Không làm gì nếu documentId là null (hoặc đặt giá trị mặc định nếu cần)
                doc.setDocumentId(null);
            }
            return doc;
        } catch (Exception ex) {
            log.error(ex.getMessage());
            throw new BusinessException(ex.getMessage());
        }
    }

    public HashMap<String, String> submitDocumentSigns(Long cid, String uid, List<DocumentActionCommandV2> documentActions) {
        try {
            HashMap<String, String> result = new HashMap<>();
            for (DocumentActionCommandV2 documentAction : documentActions) {

                if (documentAction.getDocument() == null) {
                    throw new BusinessException(ValidationCode.document_not_found);
                }
                if (documentAction.getSignMethod() == null)
                    documentAction.setSignMethod(SignMethodEnum.REMOTE.getValue());
                String requestType = documentAction.getRequestType() == null ? RequestHistoryTypeEnum.SIGN_EOFFICE.getValue() : documentAction.getRequestType();

                // check has not document to sign, raise error
                if (!documentAction.getDocument().getSignRequired()) {
                    throw new BusinessException(ValidationCode.not_yet_choice_document_to_sign);
                }

                String eoSession = StringGeneratorUtils.getUUID();

                List<PushDocumentManagementItemCommand> files = new ArrayList<>();
                List<Document> documents = new ArrayList<>();
                List<Document> signRequiredDocuments = new ArrayList<>();
                AtomicReference<String> biddingPackageCode = new AtomicReference<>(documentAction.getBiddingPackageCode());
                AtomicReference<String> authorLevel = new AtomicReference<>(documentAction.getAuthorLevel());

                DocumentItemCommand item = documentAction.getDocument();

                Document doc;
                if (item.getId() != null) {
                    doc = repository.findById(item.getId()).orElseThrow(() -> new BusinessException(ValidationCode.document_not_found));
                } else {
                    doc = repository.findByRefTypeAndRefIdAndContentTypeAndContentIdAndTypeAndStatus(
                            documentAction.getRefType(), documentAction.getRefId().toString(), item.getContentType(), item.getContentId(),
                            item.getType(), Constants.ENTITY_ACTIVE).orElse(
                            Document.builder()
                                    .companyId(cid)
                                    .name(item.getName())
                                    .refType(documentAction.getRefType())
                                    .refId(documentAction.getRefId().toString())
                                    .contentType(item.getContentType())
                                    .contentId(item.getContentId())
                                    .type(item.getType())
                                    .build());
                }

                doc.setSession(eoSession);

                String isSign = "FALSE";
                // check extension of file
                String fileExtension = FilenameUtils.getExtension(doc.getName());
                if (fileExtension != null) fileExtension = fileExtension.toLowerCase();

                String docState = requestType.equals(RequestHistoryTypeEnum.SIGN_EOFFICE.getValue()) ? doc.getState() : doc.getAgreeState();

                if (item.getSignRequired() && !Objects.equals(docState, EOStateEnum.APPROVED.getValue())) {
                    if (!fileExtension.equals("pdf"))
                        throw new BusinessException(BusinessCode.only_support_sign_with_file_type_is_pdf);

                    if (requestType.equals(RequestHistoryTypeEnum.SIGN_EOFFICE.getValue())) {
                        doc.setState(DocumentStatusEnum.SIGNING.getValue());
                    } else {
                        doc.setAgreeState(DocumentStatusEnum.SIGNING.getValue());
                    }
                    doc.setSignSource(requestType);
                    isSign = "TRUE";
                }
                doc = repository.save(doc);
                documents.add(doc);

                if (isSign.equals("TRUE")) signRequiredDocuments.add(doc);

                // lấy thông tin
                if (doc.getBiddingPackageCode() != null && biddingPackageCode == null)
                    biddingPackageCode.set(doc.getBiddingPackageCode());

                if (doc.getBiddingPackageCode() == null) doc.setBiddingPackageCode(String.valueOf(biddingPackageCode));

                // xử lý cho TH mà đã trình ký rồi
                String fileLink = doc.getApprovalFileId() == null ? item.getFileLink() : doc.getApprovalFileId();
                if (!StringFormat.isHttpOrHttpsUrl(item.getFileLink())) {
                    if (!documentAction.getSignMethod().equals(SignMethodEnum.SELF_APPROVE.getValue())) {
                        fileLink = String.format("%s/file/preview/%s?cid=%d", storagePreviewPublicUrl, fileLink, cid);
                    }
                }

                // Kiểm tra xem lần phê duyệt trước là trả lại hoặc thu hồi không, để lấy thông tin
                RequestHistory oldRequestHistory = requestHistoryRepository.findTopByCompanyIdAndRefTypeAndRefIdAndTypeAndStateNotInOrderByCreateDateDesc(
                        cid, documentAction.getRefType(), documentAction.getRefId(), requestType,
                        List.of(RequestHistoryStateEnum.ERROR.getValue(), RequestHistoryStateEnum.IN_PROGRESS.getValue()));

                // luôn lấy session đầu tiên ở phần ref
                String pushEoSession = eoSession;
                if (oldRequestHistory != null) {
                    if (List.of(
                            RequestHistoryStateEnum.RETURNED.getValue(),
                            RequestHistoryStateEnum.DRAFT.getValue()).contains(oldRequestHistory.getState())
                            && oldRequestHistory.getRequester().equals(uid)
                    ) {
                        pushEoSession = oldRequestHistory.getRefSession() == null ? oldRequestHistory.getId() : oldRequestHistory.getRefSession();
                    }
                }

                Map<String, Object> documentItemInfo = (Map<String, Object>) documentAction.getDocumentInfo().get("item");
                PushDocumentManagementItemCommand pushFile = PushDocumentManagementItemCommand.builder()
                        .application(documentItemInfo.get("application") != null ? documentItemInfo.get("application").toString() : "")
                        .refType(documentItemInfo.get("refType") != null ? documentItemInfo.get("refType").toString() : "")
                        .refId(documentItemInfo.get("refId") != null ? (String) documentItemInfo.get("refId") : "")
                        .fileInfo(documentItemInfo.get("fileInfo") != null ? (List<Map<String, Object>>) documentItemInfo.get("fileInfo") : new ArrayList<>())
                        .build();

                Map<String, Object> documentInfo = documentAction.getDocumentInfo().get("document") != null
                        ? (Map<String, Object>) documentAction.getDocumentInfo().get("document") : new HashMap<>();

                PushDocumentManagementCommand pushDocumentManagementCommand =
                        buildDispatchCommand(cid, uid, documentInfo, pushFile, item);

                RequestHistory requestHistory = RequestHistory.builder()
                        .id(eoSession)
                        .companyId(cid)
                        .requester(uid)
                        .refId(documentAction.getRefId())
                        .refType(documentAction.getRefType())
                        .authorLevel(String.valueOf(authorLevel)) // cấp thẩm quyền
                        .biddingPackageCode(String.valueOf(biddingPackageCode)) // mã gói thầu
                        .title(documentAction.getTitle())
                        .content(documentAction.getContent())
                        .type(requestType)
                        .state(RequestHistoryStateEnum.IN_PROGRESS.getValue())
                        .filterOption(documentAction.getFilterOption())
                        .requestContent(JsonObject.mapFrom(pushDocumentManagementCommand).toString())
                        .refOption(documentAction.getRefOption())
                        .signMethod(documentAction.getSignMethod())
                        .refSession(!Objects.equals(pushEoSession, eoSession) ? pushEoSession : null)
                        .build();
                requestHistory = requestHistoryRepository.save(requestHistory);

                HashMap res;

                try {
                    // Validate
                    if (!requestHistory.getType().equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
//                    validateBeforSign(cid, uid, documentAction.getRefType(), documentAction.getRefId(), documents);
                    }

//                if (documentAction.getSignMethod().equals(SignMethodEnum.SELF_APPROVE.getValue())) {
//                    res = (HashMap) pushToDocumentSign(cid, uid, doc.getNotes(), pushDocumentManagementCommand);
////                    res = new HashMap<>() {{
////                        put("statusCode", 1);
////                    }};
//                } else {
////                    res = eofficeService.postSigning(companyId, eOfficePushCommand);
//                    sleep(500);
//                    res = (HashMap) pushToDocumentSign(cid, uid, doc.getNotes(), pushDocumentManagementCommand);
////                    res = new HashMap<>() {{
////                        put("statusCode", 1);
////                    }};
//                }
                    res = (HashMap) pushToDocumentSign(cid, uid, doc.getNotes(), pushDocumentManagementCommand);
                } catch (Exception ex) {
                    requestHistory.setResponseContent(ex.getMessage());
                    requestHistory.setState(RequestHistoryStateEnum.ERROR.getValue());
                    requestHistoryRepository.save(requestHistory);

                    updateDocumentState(signRequiredDocuments, EOStateEnum.DRAFT, ReceiveEOfficeCommand.builder().build(), requestHistory);

                    throw new BusinessException(ex.getMessage());
                }

                if (!res.containsKey("statusCode")) {
                    requestHistory.setResponseContent(res.toString());
                    requestHistory.setState(RequestHistoryStateEnum.ERROR.getValue());
                    requestHistoryRepository.save(requestHistory);

                    updateDocumentState(signRequiredDocuments, EOStateEnum.DRAFT, ReceiveEOfficeCommand.builder().build(), requestHistory);

                    throw new BusinessException(BusinessCode.signing_failed);
                }
                if ((Integer) res.get("statusCode") != 1) {
                    requestHistory.setResponseContent(res.toString());
                    requestHistory.setState(RequestHistoryStateEnum.ERROR.getValue());
                    requestHistoryRepository.save(requestHistory);

                    updateDocumentState(signRequiredDocuments, EOStateEnum.DRAFT, ReceiveEOfficeCommand.builder().build(), requestHistory);

                    throw new BusinessException(BusinessCode.signing_failed);
                }

                updateRefState(cid, documentAction.getRefType(), documentAction.getRefId().toString(), EOStateEnum.SIGNING,
                        documents, null, requestHistory);

                // self approving
//            if (documentAction.getSignMethod().equals(SignMethodEnum.SELF_APPROVE.getValue())) {
//                // mockup approving
//                this.mockupApprove(cid, uid, pushEoSession, documentAction.getType(), files,
//                        documentAction.getPromulgateNumber(), documentAction.getApprovedDate());
//            }

                result.put("result", String.format("push to Document Management success [session=%s]", pushEoSession));

            }
            return result;

        } catch (Exception ex) {
            log.error(ex.getMessage());
            throw new BusinessException(ex.getMessage());
        }
    }

    /**
     * send to E-Office
     *
     * @param documentAction
     * @return
     */
    //@Transactional
    public List<Document> sign(Long companyId, String uid, DocumentActionCommand documentAction) {
        try {
            HashMap<String, String> result = new HashMap<>();

            if (documentAction.getDocuments().size() == 0) {
                throw new BusinessException(ValidationCode.document_not_found);
            }

            if (documentAction.getSignMethod() == null) documentAction.setSignMethod(SignMethodEnum.REMOTE.getValue());
            String requestType = documentAction.getRequestType() == null ? RequestHistoryTypeEnum.SIGN_EOFFICE.getValue() : documentAction.getRequestType();

            // check has not document to sign, raise error
            List<DocumentItemCommand> signDocuments = documentAction.getDocuments().stream().filter(
                    DocumentItemCommand::getSignRequired).collect(Collectors.toList());
            if (signDocuments.isEmpty()) {
                throw new BusinessException(ValidationCode.not_yet_choice_document_to_sign);
            }

            String eoSession = StringGeneratorUtils.getUUID();

            List<PushEOfficeItemCommand> files = new ArrayList<>();
            List<Document> documents = new ArrayList<>();
            List<Document> signRequiredDocuments = new ArrayList<>();
            AtomicReference<String> biddingPackageCode = new AtomicReference<>(documentAction.getBiddingPackageCode());
            AtomicReference<String> authorLevel = new AtomicReference<>(documentAction.getAuthorLevel());

            documentAction.getDocuments().forEach(item -> {
                Map<String, Object> res = new HashMap<>();
                Document doc;
                if (item.getId() != null) {
                    doc = repository.findById(item.getId()).orElseThrow(() -> new BusinessException(ValidationCode.document_not_found));
                } else {
                    doc = repository.findByRefTypeAndRefIdAndContentTypeAndContentIdAndTypeAndStatus(
                            documentAction.getRefType(), documentAction.getRefId().toString(), item.getContentType(), item.getContentId(),
                            item.getType(), Constants.ENTITY_ACTIVE).orElse(
                            Document.builder()
                                    .companyId(companyId)
                                    .name(item.getName())
                                    .refType(documentAction.getRefType())
                                    .refId(documentAction.getRefId().toString())
                                    .contentType(item.getContentType())
                                    .contentId(item.getContentId())
                                    .type(item.getType())
                                    .build());
                }

                doc.setSession(eoSession);

                String isSign = "FALSE";
                // check extension of file
                String fileExtension = FilenameUtils.getExtension(doc.getName());
                if (fileExtension != null) fileExtension = fileExtension.toLowerCase();

                String docState = requestType.equals(RequestHistoryTypeEnum.SIGN_EOFFICE.getValue()) ? doc.getState() : doc.getAgreeState();

                if (item.getSignRequired() && !Objects.equals(docState, EOStateEnum.APPROVED.getValue())) {
                    if (!fileExtension.equals("pdf"))
                        throw new BusinessException(BusinessCode.only_support_sign_with_file_type_is_pdf);

                    if (requestType.equals(RequestHistoryTypeEnum.SIGN_EOFFICE.getValue())) {
                        doc.setState(DocumentStatusEnum.SIGNING.getValue());
                    } else {
                        doc.setAgreeState(DocumentStatusEnum.SIGNING.getValue());
                    }
                    doc.setSignSource(requestType);
                    isSign = "TRUE";
                }

                doc = repository.save(doc);

                documents.add(doc);

                if (isSign.equals("TRUE")) signRequiredDocuments.add(doc);

                // lấy thông tin
                if (doc.getBiddingPackageCode() != null && biddingPackageCode == null)
                    biddingPackageCode.set(doc.getBiddingPackageCode());

                if (doc.getBiddingPackageCode() == null) doc.setBiddingPackageCode(String.valueOf(biddingPackageCode));

                // xử lý cho TH mà đã trình ký rồi
                String fileLink = doc.getApprovalFileId() == null ? item.getFileLink() : doc.getApprovalFileId();
                if (!StringFormat.isHttpOrHttpsUrl(item.getFileLink())) {
                    if (!documentAction.getSignMethod().equals(SignMethodEnum.SELF_APPROVE.getValue())) {
                        fileLink = String.format("%s/file/preview/%s?cid=%d", storagePreviewPublicUrl, fileLink, companyId);
                    }
                }

                files.add(PushEOfficeItemCommand.builder()
                        .id(doc.getId())
                        .isSign(isSign)
                        .fileName(doc.getName())
                        .fileUrl(fileLink).build());

            });

            // Kiểm tra xem lần phê duyệt trước là trả lại hoặc thu hồi không, để lấy thông tin
            RequestHistory oldRequestHistory = requestHistoryRepository.findTopByCompanyIdAndRefTypeAndRefIdAndTypeAndStateNotInOrderByCreateDateDesc(
                    companyId, documentAction.getRefType(), documentAction.getRefId().toString(), requestType,
                    List.of(RequestHistoryStateEnum.ERROR.getValue(), RequestHistoryStateEnum.IN_PROGRESS.getValue()));

            // luôn lấy session đầu tiên ở phần ref
            String pushEoSession = eoSession;
            if (oldRequestHistory != null) {
                if (List.of(
                        RequestHistoryStateEnum.RETURNED.getValue(),
                        RequestHistoryStateEnum.DRAFT.getValue()).contains(oldRequestHistory.getState())
                        && oldRequestHistory.getRequester().equals(uid)
                ) {
                    pushEoSession = oldRequestHistory.getRefSession() == null ? oldRequestHistory.getId() : oldRequestHistory.getRefSession();
                }
            }

            PushEOfficeCommand eOfficePushCommand = PushEOfficeCommand.builder()
                    .transactionId(pushEoSession)
                    .serial(pushEoSession)
                    .requester(documentAction.getRequester())
                    .requestType(documentAction.getRequestType())
                    .type(documentAction.getType())
                    .title(String.format("[%s] %s", "DP", documentAction.getTitle()))
                    .content(documentAction.getContent())
                    .additions(documentAction.getAdditions())
                    .files(files)
                    .build();

            RequestHistory requestHistory = RequestHistory.builder()
                    .id(eoSession)
                    .companyId(companyId)
                    .requester(uid)
                    .refId(documentAction.getRefId().toString())
                    .refType(documentAction.getRefType())
                    .authorLevel(String.valueOf(authorLevel)) // cấp thẩm quyền
                    .biddingPackageCode(String.valueOf(biddingPackageCode)) // mã gói thầu
                    .title(documentAction.getTitle())
                    .content(documentAction.getContent())
                    .type(requestType)
                    .state(RequestHistoryStateEnum.IN_PROGRESS.getValue())
                    .filterOption(documentAction.getFilterOption())
                    .requestContent(JsonObject.mapFrom(eOfficePushCommand).toString())
                    .refOption(documentAction.getRefOption())
                    .signMethod(documentAction.getSignMethod())
                    .refSession(!Objects.equals(pushEoSession, eoSession) ? pushEoSession : null)
                    .build();
            requestHistory = requestHistoryRepository.save(requestHistory);

            HashMap res;

            try {
                // Validate
                if (!requestHistory.getType().equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
                    validateBeforSign(companyId, uid, documentAction.getRefType(), documentAction.getRefId(), documents);
                }

                if (documentAction.getSignMethod().equals(SignMethodEnum.SELF_APPROVE.getValue())) {
                    res = new HashMap<>() {{
                        put("statusCode", 1);
                    }};
                } else {
//                    res = eofficeService.postSigning(companyId, eOfficePushCommand);
                    res = new HashMap<>() {{
                        put("statusCode", 1);
                    }};
                }
            } catch (Exception ex) {
                requestHistory.setResponseContent(ex.getMessage());
                requestHistory.setState(RequestHistoryStateEnum.ERROR.getValue());
                requestHistoryRepository.save(requestHistory);

                updateDocumentState(signRequiredDocuments, EOStateEnum.DRAFT, ReceiveEOfficeCommand.builder().build(), requestHistory);

                throw new BusinessException(ex.getMessage());
            }

            if (!res.containsKey("statusCode")) {
                requestHistory.setResponseContent(res.toString());
                requestHistory.setState(RequestHistoryStateEnum.ERROR.getValue());
                requestHistoryRepository.save(requestHistory);

                updateDocumentState(signRequiredDocuments, EOStateEnum.DRAFT, ReceiveEOfficeCommand.builder().build(), requestHistory);

                throw new BusinessException(BusinessCode.signing_failed);
            }
            if ((Integer) res.get("statusCode") != 1) {
                requestHistory.setResponseContent(res.toString());
                requestHistory.setState(RequestHistoryStateEnum.ERROR.getValue());
                requestHistoryRepository.save(requestHistory);

                updateDocumentState(signRequiredDocuments, EOStateEnum.DRAFT, ReceiveEOfficeCommand.builder().build(), requestHistory);

                throw new BusinessException(BusinessCode.signing_failed);
            }

            updateRefState(companyId, documentAction.getRefType(), documentAction.getRefId().toString(), EOStateEnum.SIGNING,
                    documents, null, requestHistory);

            // self approving
            if (documentAction.getSignMethod().equals(SignMethodEnum.SELF_APPROVE.getValue())) {
                // mockup approving
                this.mockupApprove(companyId, uid, pushEoSession, documentAction.getType(), files,
                        documentAction.getPromulgateNumber(), documentAction.getApprovedDate());
            }

            result.put("result", String.format("push to EO success [session=%s]", pushEoSession));

            return documents;

        } catch (Exception ex) {
            log.error(ex.getMessage());
            throw new BusinessException(ex.getMessage());
        }
    }

    /**
     * ex.getMessage()
     * update data from eoffice
     *
     * @param companyId
     * @param uid
     * @param documentAction
     * @return
     */
    @Transactional
    public HashMap<String, String> receiveEOffice(Long companyId, String uid, ReceiveEOfficeCommand documentAction) {
        log.info("[Debug - begin] eofficeSignOff=" + documentAction.toString());

        if (documentAction.getSignSource() == null) documentAction.setSignSource(SignMethodEnum.REMOTE.getValue());

        HashMap<String, String> result = new HashMap<>();

        String eoSession = documentAction.getDocumentNo();

        RequestHistory requestHistory = StaticContextAccessor.getBean(RequestHistoryRepository.class).findById(eoSession)
                .orElseThrow(() -> new BusinessException(BusinessCode.session_eoffice_not_match));

        if (List.of(
                RequestHistoryStateEnum.RETURNED.getValue(),
                RequestHistoryStateEnum.DRAFT.getValue()).contains(requestHistory.getState()) &&
                requestHistory.getRefSession() == null) {
            requestHistory = requestHistoryRepository.findTopByCompanyIdAndRefSessionAndStatusOrderByCreateDateDesc(
                    companyId, eoSession, Constants.ENTITY_ACTIVE);
        }

        List<Document> docs;

        EOStateEnum state = EOStateEnum.of(documentAction.getStatus());
        switch (Objects.requireNonNull(state)) {
            case APPROVED:
                log.info("[Debug - APPROVED] =" + documentAction.getFiles().toString());
                try {

                    if (!documentAction.getFiles().isEmpty()) {
                        List<String> ids = documentAction.getFiles().stream().map(ReceiveEOfficeItemCommand::getId).collect(Collectors.toList());

                        docs = repository.findByIdIn(new HashSet<>(ids));
                    } else {
                        docs = new ArrayList<>();
                    }

                    if (!Objects.equals(requestHistory.getState(), EOStateEnum.APPROVED.getValue())
                            && !Objects.equals(requestHistory.getAuthorLevel(), AuthorityLevelEnum.AUTHORITY_LEVEL_GENERAL_ASSEMBLY.getValue())) {
                        //@@@ nếu là cấp thẩm quyền HĐQT ký, thì ko chuyển trạng thái
                        this.updateRefState(companyId, requestHistory.getRefType(), requestHistory.getRefId().toString(), state, docs,
                                documentAction, requestHistory);
                    }
                    this.updateDocumentState(docs, state, documentAction, requestHistory);

                } catch (Exception ex) {
                    log.error(ex.getMessage());
                    requestHistory.setResponseContent(ex.getMessage());
                }
                break;
            case RETURNED:
            case REJECTED:
            case CANCELED:
            case DRAFT:
                log.info("[Debug - other] =" + state);

                if (requestHistory.getType().equals(RequestHistoryTypeEnum.AGREEMENT_EOFFICE.getValue())) {
                    docs = repository.findBySessionAndAgreeStateAndStatus(
                            requestHistory.getId(), DocumentStatusEnum.SIGNING.getValue(), Constants.ENTITY_ACTIVE);
                } else {
                    docs = repository.findBySessionAndStateAndStatus(
                            requestHistory.getId(), DocumentStatusEnum.SIGNING.getValue(), Constants.ENTITY_ACTIVE);
                }

                try {
                    this.updateRefState(companyId, requestHistory.getRefType(), requestHistory.getRefId().toString(), state,
                            documentAction.getReason(), docs, documentAction, requestHistory);
                    this.updateDocumentState(docs, state, documentAction, requestHistory);
                } catch (Exception ex) {
                    log.error(ex.getMessage());
                    requestHistory.setResponseContent(ex.getMessage());
                }
                break;
            case SIGNING:
                // inProcessing
                break;
            default:
                log.info(state.getValue());
        }

        requestHistory.setState(state.getValue());
        requestHistory.setResponder(uid);
        requestHistory.mapResponseContent(JsonObject.mapFrom(documentAction).toString());
        requestHistory.adjustEOfficeStep(documentAction);
        StaticContextAccessor.getBean(RequestHistoryRepository.class).save(requestHistory);

        return result;
    }

    private HashMap<String, Integer> trackingAction(String type, String refType, List<String> refIds, String contentType, String contentId, String source) {
        List<ActionHistory> actionHistories = actionHistoryRepository.findByTypeAndRefTypeAndRefIdInAndContentTypeAndContentIdAndSource(
                type, refType, refIds, contentType, contentId, source);

        if (actionHistories.size() == 0) return new HashMap<>();
        return (HashMap<String, Integer>) actionHistories.stream().collect(
                Collectors.toMap(ActionHistory::getRefId, ActionHistory::getCount));

    }

    public List<DocumentDto> getForPortal(Long cid, String portalUserId, String refType, String refId) {
        //List<String> refTypes = Arrays.asList("BiddingPackageLetter", "BiddingDocument", "BiddingPackageQA", "BiddingPackageQA_HSDT");
        List<String> refTypes = new ArrayList<>();
        List<Document> docs = repository.findByBiddingPackageCodeAndStatusForPortal(refId, refTypes, Constants.ENTITY_ACTIVE);

        List<DocumentDto> documentDtos = MapperUtils.map(docs, DocumentDto.class);
        if (!documentDtos.isEmpty()) {
            Optional<VendorUser> vendorUser = StaticContextAccessor.getBean(VendorUserRepository.class).findByUidAndStatus(portalUserId, Constants.ENTITY_ACTIVE);

            if (vendorUser.isEmpty()) return documentDtos;

            List<String> documentIds = documentDtos.stream().map(DocumentDto::getId).collect(Collectors.toList());

            HashMap<String, Integer> histories = trackingAction(ActionTypeEnum.DOWNLOAD.getValue(),
                    Document.class.getSimpleName(), documentIds, VendorUser.class.getSimpleName(),
                    vendorUser.get().getVendorCode(), FromSourceEnum.PORTAL.getValue());

            if (histories.isEmpty()) return documentDtos;

            for (DocumentDto item : documentDtos) {
                if (histories.containsKey(item.getId())) {
                    item.setDownCount(histories.get(item.getId()));
                }
            }
        }

        return documentDtos;
    }

    public List<DocumentDto> submitBiddingPackageDocument(Long cid, Set<String> ids, String vendorCode, String state) {
        List<Document> docs = repository.findByIdIn(ids);
        // check enough type of document
        for (Document doc : docs) {
            // DocumentStatusEnum.ATTENDED.getValue()
            doc.setState(DocumentStatusEnum.ATTENDED.getValue());
            doc.setSubmitPerson(vendorCode);
        }
        docs = repository.saveAll(docs);

        return MapperUtils.map(docs, DocumentDto.class);
    }

    public List<DocumentDto> cancelBiddingPackageDocument(Long cid, Set<String> ids, String vendorCode, String state, String reason) {
        List<Document> docs = repository.findByIdIn(ids);
        // check enough type of document
        for (Document doc : docs) {
            doc.setStatus(Constants.STATE_COMPLETED);
            doc.setSubmitPerson(vendorCode);

            DocumentDto documentDto = trackingUpload(cid, doc.getCreateBy(), doc.getId(), vendorCode, "PORTAL");
            HashMap<String, Object> changeCmd = new HashMap<>() {{
                put("refType", Document.class.getSimpleName());
                put("refId", doc.getCreateBy().concat(doc.getBiddingPackageCode()).concat(doc.getType()).concat(documentDto.getCount().toString()));
                put("state", doc.getState());
                put("executedPerson", doc.getCreateBy());
                put("executedAt", Instant.now());
                put("content", reason);
            }};
            applicationEventPublisher.publishEvent(new AsyncChangeStateEvent(this, cid, 0, "AsyncChangeStateEvent", changeCmd));
        }
        docs = repository.saveAll(docs);

        return MapperUtils.map(docs, DocumentDto.class);
    }

    public List<DocumentDto> getForPortalByDocType(Long cid, String refType, String refId, String vendorCode, String createBy, List<String> docTypes) {
//        List<String> refTypes = Arrays.asList("BiddingPackageLetter", "BiddingDocument");

        String[] docTypesArr = (docTypes == null || docTypes.isEmpty()) ? null : docTypes.toArray(new String[0]);

        List<Document> docs = repository.findByBiddingPackageCodeAndStatusForPortalSubmited(refId, vendorCode, createBy, docTypesArr, Constants.ENTITY_ACTIVE);
        return MapperUtils.map(docs, DocumentDto.class);
    }

    public DocumentDto decodeSecret(Long companyId, String userId, String id) throws Exception {
        Document document = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        if (!(document.getSecret() != null && document.getDecodeSecretDate() == null)) {
            throw new BusinessException(ValidationCode.document_is_decoded_or_have_not_secret);
        }

        // cần phải check gói thầu đang ở trạng thái Mở Thầu
        if (document.getBiddingPackageCode() == null) {
            Object[] data = {document.getName()};
            String errorMsg = MessageContext.getMessage("document_is_not_in_any_package", data);
            throw new BusinessException(errorMsg);
        }

        BiddingPackage biddingPackage = StaticContextAccessor.getBean(BiddingPackageRepository.class)
                .findByCodeAndStatus(document.getBiddingPackageCode(), Constants.ENTITY_ACTIVE)
                .orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        if (!Objects.equals(biddingPackage.getState(), BiddingPackageEnum.OPEN_BIDDING.getValue())) {
            Object[] data = {biddingPackage.getCode(), biddingPackage.getState()};
            String errorMsg = MessageContext.getMessage("package_has_state_not_allow", data);
            throw new BusinessException(errorMsg);
        }

        // mã hóa mật khẩu
        document.setSecret(decodeSecret(document.getSecret()));
        document.setDecodeSecretDate(Instant.now());
        document = repository.save(document);

        return MapperUtils.map(document, DocumentDto.class);
    }

    public Boolean checkExist(Long companyId, String userId, String refType, String refId,
                              DocumentCheckExistCommand cmd, String createBy) throws Exception {

        return repository.existsByCompanyIdAndRefTypeAndRefIdAndCreateByAndNameAndStatusIn(
                companyId, refType, refId, userId, cmd.getName(), List.of(1));
    }

    public DocumentDto trackingDownload(Long companyId, String userId, String id, Object payload, String source) {
        Document document = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        ActionHistoryCommand actionHistoryCommand = MapperUtils.map(payload, ActionHistoryCommand.class);

        ActionHistory actionHistory = actionHistoryRepository.findByTypeAndRefTypeAndRefIdAndContentTypeAndContentId(
                ActionTypeEnum.DOWNLOAD.getValue(),
                Document.class.getSimpleName(), id,
                VendorUser.class.getSimpleName(), actionHistoryCommand.getVendorCode()
        ).orElse(
                ActionHistory.builder()
                        .count(1)
                        .type(ActionTypeEnum.DOWNLOAD.getValue())
                        .refType(Document.class.getSimpleName())
                        .refId(id)
                        .contentType(VendorUser.class.getSimpleName())
                        .contentId(actionHistoryCommand.getVendorCode())
                        .source(source)
                        .build()
        );
        if (!actionHistory.isNew()) {
            actionHistory.setCount(actionHistory.getCount() + 1);
        }
        actionHistoryRepository.save(actionHistory);

        DocumentDto documentDto = MapperUtils.map(document, DocumentDto.class);
        documentDto.setDownCount(actionHistory.getCount());
        return documentDto;
    }

    public List<DocumentDto> trackingHistory(Long cid, String uid, DocumentTrackingHistoryCommand payload) {
        List<Document> documents = repository.findSignedByRefTypeAndRefIdAndStatus(
                payload.getBiddingPackageCode(), payload.getRefType(), payload.getRefId(), Constants.ENTITY_ACTIVE);

        List<DocumentDto> documentDtos = MapperUtils.map(documents, DocumentDto.class);

        List<String> documentIds = documentDtos.stream().map(DocumentDto::getId).collect(Collectors.toList());

        HashMap<String, Integer> histories = trackingAction(ActionTypeEnum.DOWNLOAD.getValue(),
                Document.class.getSimpleName(), documentIds, VendorUser.class.getSimpleName(),
                payload.getVendorCode(), FromSourceEnum.PORTAL.getValue());

        if (histories.isEmpty()) return documentDtos;

        for (DocumentDto item : documentDtos) {
            if (histories.containsKey(item.getId())) {
                item.setDownCount(histories.get(item.getId()));
            }
        }

        return documentDtos;
    }

    public DocumentDto trackingUpload(Long companyId, String userId, String id, String vendorCode, String source) {
        Document document = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));
        String key = document.getType().concat(document.getCreateBy()).concat(document.getBiddingPackageCode());
        ActionHistory actionHistory = actionHistoryRepository.findByTypeAndRefTypeAndRefIdAndContentTypeAndContentId(
                ActionTypeEnum.UPLOAD.getValue(),
                Document.class.getSimpleName(), key,
                Document.class.getSimpleName(), vendorCode
        ).orElse(
                ActionHistory.builder()
                        .count(1)
                        .type(ActionTypeEnum.UPLOAD.getValue())
                        .refType(Document.class.getSimpleName())
                        .refId(key)
                        .contentType(Document.class.getSimpleName())
                        .contentId(vendorCode)
                        .source(source)
                        .build()
        );
        if (!actionHistory.isNew()) {
            actionHistory.setCount(actionHistory.getCount() + 1);
        }
        actionHistoryRepository.save(actionHistory);

        DocumentDto documentDto = MapperUtils.map(document, DocumentDto.class);
        documentDto.setDownCount(actionHistory.getCount());
        documentDto.setCount(actionHistory.getCount());
        return documentDto;
    }

    public Integer getUploadDocument(Long companyId, String userId, String id, String source) {

        ActionHistory actionHistory = actionHistoryRepository.findByTypeAndRefTypeAndRefIdAndContentType(
                ActionTypeEnum.UPLOAD.getValue(),
                Document.class.getSimpleName(), id,
                Document.class.getSimpleName()
        ).orElse(
                ActionHistory.builder()
                        .count(1)
                        .type(ActionTypeEnum.UPLOAD.getValue())
                        .refType(Document.class.getSimpleName())
                        .refId(id)
                        .contentType(Document.class.getSimpleName())
                        .source(source)
                        .build()
        );
        if (!actionHistory.isNew()) {
            actionHistory.setCount(actionHistory.getCount() + 1);
        }
        return actionHistory.getCount();
    }

    public boolean eventAsync(Long cid, String uid) {
        applicationEventPublisher.publishEvent(new AsyncCommonEvent(this, cid, 0, "eventKey", null));
//        publisher.publishEvent(new AsyncTestEvent(this));
        return true;
    }

    public DocumentDto putPublic(Long cid, String uid, String id, HashMap<String, Object> payload) {
        Document document = repository.findById(id).orElseThrow(() -> new BusinessException(ValidationCode.not_found));

        int isPublic = (int) payload.get("isPublic");
        document.setIsPublic(isPublic);
        repository.save(document);

        DocumentDto documentDto = MapperUtils.map(document, DocumentDto.class);
        return documentDto;
    }

    public List<DocumentPortalPublicDto> getUserGuideForPortal(Long cid, String uid) {
        String refId = "VendorUserGuide";
        String refType = "VendorUserGuide";
        String type = "DOC_TYPE_USER_GUIDE";

        Locale locale = LocaleContextHolder.getLocale();

        List<Document> docs = repository.findByRefTypeAndRefIdAndStatus2(cid, refType, refId, type, Constants.ENTITY_ACTIVE, locale.getLanguage());

        List<DocumentPortalPublicDto> documentPortalPublicDtos = MapperUtils.map(docs, DocumentPortalPublicDto.class);
        documentPortalPublicDtos.forEach(doc -> {
            doc.setFileUrl(String.format("%s/file/preview/%s?cid=%d", storagePreviewPublicUrl, doc.getFileId(), cid));
        });
        return documentPortalPublicDtos;
    }
}

