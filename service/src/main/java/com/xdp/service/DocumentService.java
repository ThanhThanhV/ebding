package com.xdp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.xdp.bsr.exception.BsrException;
import com.xdp.bsrlib.utils.AESUtil;
import com.xdp.bsrlib.utils.enums.BiddingTypeEnum;
import com.xdp.bsrlib.utils.enums.DocumentTypeEnum;
import com.xdp.command.*;
import com.xdp.dto.DocumentDto;
import com.xdp.dto.PolicyAndDeployNoticeDto;
import com.xdp.event.PolicyAnDeployEvent;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StringGeneratorUtils;
import com.xdp.utils.enums.*;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Log4j2
public class DocumentService extends BaseService<Document, String, DocumentRepository> implements Loggable {

    @Value("${nspace.externService.storage.previewUri:https://api.xdp.vn/xdp/storage}")
    public String storagePreviewPublicUrl;
    @Value("${nspace.encrypt.key:1234567890123456}")
    public String cryptKey; //16bytes
    private final String cryptSalt = "12345678";
    private final String cryptIV = "1234567890123456"; //16bytes

    private final PushToSap push;
    private DeploymentTeamRepository deploymentTeamRepository;
    private PolicyAndDeployRepository policyAndDeployRepository;
    private VendorSelectionPlanRepository vendorSelectionPlanRepository;

    private AppraisalBiddingDocumentRepository appraisalBiddingDocumentRepository;
    private EstimateAppraisalRepository estimateAppraisalRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageLetterRepository biddingPackageLetterRepository;
    private final RequestForQuotationRepository requestForQuotationRepository;
    public DocumentService(DocumentRepository repository, PushToSap _push,
                           ApplicationEventPublisher _applicationEventPublisher,
                           PolicyAndDeployRepository _policyAndDeployRepository,
                           AppraisalBiddingDocumentRepository _appraisalBiddingDocumentRepository,
                           EstimateAppraisalRepository _estimateAppraisalRepository,
                           DeploymentTeamRepository _deploymentTeamRepository,
                           VendorSelectionPlanRepository _vendorSelectionPlanRepository,
                           BiddingPackageRepository biddingPackageRepository,
                           BiddingPackageLetterRepository _biddingPackageLetterRepository,
                           RequestForQuotationRepository requestForQuotationRepository) {
        super(repository);
        this.push = _push;
        this.policyAndDeployRepository = _policyAndDeployRepository;
        this.vendorSelectionPlanRepository = _vendorSelectionPlanRepository;
        this.applicationEventPublisher = _applicationEventPublisher;
        this.appraisalBiddingDocumentRepository = _appraisalBiddingDocumentRepository;
        this.estimateAppraisalRepository = _estimateAppraisalRepository;
        this.deploymentTeamRepository = _deploymentTeamRepository;
        this.biddingPackageRepository = biddingPackageRepository;
        this.biddingPackageLetterRepository = _biddingPackageLetterRepository;
        this.requestForQuotationRepository = requestForQuotationRepository;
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

                if (document.getState() == null) document.setState(DocumentStatusEnum.DRAFT.getValue());

            } else {
                document = this.update(document.getId(), payload, userId, companyId);
            }
            // encrypt password to aes
            if (entity.getSecret() != null) document.setSecret(encodeSecret(entity.getSecret()));
            document = repository.save(document);

            return document;

        } catch (Exception ex) {
            throw new BsrException(500, ex.getMessage());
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

    public Page<DocumentDto> filterByRef(String refType, String refId, String createBy, Pageable pageable) {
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
            docs = repository.findByRefTypeAndRefIdAndStatus(refType, refId, createBy, Constants.ENTITY_ACTIVE, pageable);
        }
        List<DocumentDto> dtos = MapperUtils.map(docs.getContent(), DocumentDto.class);
        return new PageImpl<>(dtos, pageable, docs.getTotalElements());
    }

    public Page<DocumentDto> filterSignedByRef(String refType, String refId, Pageable pageable) {
        Page<Document> docs;
        if (Objects.equals(refType, BiddingPackage.class.getSimpleName())) {
            List<String> ids = estimateAppraisalIdsByBiddingPackageCode(refId);

            if (ids.isEmpty()) {
                docs = repository.findSignedByBiddingPackageCodeAndStatus(refId, Constants.ENTITY_ACTIVE, pageable);

            } else {
                // lấy thêm file từ thẩm định dự toán
                docs = repository.findSignedByBiddingPackageCodeAndEstimatedAndStatus(refId, ids, Constants.ENTITY_ACTIVE, pageable);
            }

        } else if (Objects.equals(refType, BiddingPackageLetter.class.getSimpleName())) {
            BiddingPackageLetter biddingPackageLetter = biddingPackageLetterRepository.findById(refId)
                    .orElseThrow(() -> new BsrException(400, "not-found"));

//            List<String> refTypes = Arrays.asList("BiddingPackageLetter", "BiddingDocument");

            docs = repository.findByBiddingPackageCodeAndStatusForPortal2(biddingPackageLetter.getBiddingPackageCode(), refType, refId, Constants.ENTITY_ACTIVE, pageable);

        } else {
            docs = repository.findSignedByRefTypeAndRefIdAndStatus(refType, refId, Constants.ENTITY_ACTIVE, pageable);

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

    private void deleteDocument(String contentType, String refId, String refType){
        List<Document> documents = repository.findByRefTypeAndRefIdAndContentType(refType, refId, contentType);
        if(documents.size() > 0){
            repository.deleteAll(documents);
        }
    }

    private void updateRefState(Long companyId, String refType, String refId, EOStateEnum state, String reason, List<Document> docs) {
        // chủ trương & tổ triển khai
        // PolicyAndDeploy
        if (Objects.equals(refType, PolicyAndDeploy.class.getSimpleName())) {
            PolicyAndDeploy policyAndDeploys = policyAndDeployRepository.findById(refId)
                    .orElseThrow(() -> new BsrException(400, "not-found"));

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
                StaticContextAccessor.getBean(PolicyAndDeployService.class).changeStatePolicyAndDeploy(
                        companyId, null, policyAndDeploys.getId(), nexState, reason);

                // check estimate team
                if (policyAndDeploys.getPrNumber() != null) {
                    Set<String> prNumbers = Arrays.stream(policyAndDeploys.getPrNumber().split(","))
                            .collect(Collectors.toSet());
                    StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateCostEstimateProcessV2(
                            companyId, nexState, prNumbers);
                } else {
                    // nếu tạo tổ thỉ kiểm tra danh sách nhân viên
                    List<PolicyDeployAndTeam> members = deploymentTeamRepository.getAllWhereCreateFromPR(policyAndDeploys.getId());
                    if (members.size() > 0) {
                        Set<String> prNumbers = Arrays.stream(members.get(0).getPrNumber().split(","))
                                .collect(Collectors.toSet());
                        StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateCostEstimateProcessV2(
                                companyId, nexState, prNumbers);
                    }
                }

                // send notification to team group -> event
                PolicyAndDeployNoticeDto data = PolicyAndDeployNoticeDto.builder()
                        .id(policyAndDeploys.getId())
                        .state(nexState)
                        .companyId(companyId)
                        .build();
                applicationEventPublisher.publishEvent(new PolicyAnDeployEvent(companyId, data));
            }
        }
        // VendorSelectionPlan
        else if (Objects.equals(refType, VendorSelectionPlan.class.getSimpleName())) {
            VendorSelectionPlan vendorSelectionPlans = vendorSelectionPlanRepository.findById(refId)
                    .orElseThrow(() -> new BsrException(400, "not-found"));

            String nexState = null;
            if (state == EOStateEnum.APPROVED) {
                nexState = VspStateEnum.APPROVED.getValue();

            } else if (state == EOStateEnum.REJECTED) {
                nexState = VspStateEnum.REJECTED.getValue();

            } else if (state == EOStateEnum.CANCELED) {
                nexState = VspStateEnum.CANCEL.getValue();

            } else if (state == EOStateEnum.SIGNING) {
                nexState = VspStateEnum.PENDING.getValue();

            } else if (state == EOStateEnum.RETURNED) {
                nexState = VspStateEnum.RECALL.getValue();

            } else {
                // policyState = null;
            }
            if (nexState != null) {
                StaticContextAccessor.getBean(VendorSelectionPlanService.class).changeState(companyId, null, vendorSelectionPlans.getId(), nexState, null);
            }

        }
        // AppraisalBiddingDocument
        else if (Objects.equals(refType, AppraisalBiddingDocument.class.getSimpleName())) {
            AppraisalBiddingDocument appraisalBiddingDocument = appraisalBiddingDocumentRepository.findById(refId)
                    .orElseThrow(() -> new BsrException(400, "not-found"));

            String nexState = null;
            if (state == EOStateEnum.APPROVED) {
                if (Objects.equals(appraisalBiddingDocument.getAccept(), "true")) {
                    nexState = Constants.APPROVED;
                } else {
                    nexState = Constants.ADJUST;
                }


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
                // policyState = null;
            }
            if (nexState != null) {
                StaticContextAccessor.getBean(AppraisalBiddingDocumentService.class).changeState(
                        companyId, null, appraisalBiddingDocument.getId(), nexState);
            }
        }
        // EstimateAppraisal
        else if (Objects.equals(refType, EstimateAppraisal.class.getSimpleName())) {
            EstimateAppraisal estimateAppraisal = estimateAppraisalRepository.findById(refId)
                    .orElseThrow(() -> new BsrException(400, "not-found"));

            String nexState = null;
            if (state == EOStateEnum.APPROVED) {
                if (Objects.equals(estimateAppraisal.getEvaluationResult(), "validEstimate")) {
                    nexState = EstimateAppraisalEnum.APPROVED.getValue();
                } else {
                    nexState = EstimateAppraisalEnum.REWORK.getValue();
                }

            } else if (state == EOStateEnum.REJECTED) {
                nexState = EstimateAppraisalEnum.CANCELED.getValue();

            } else if (state == EOStateEnum.CANCELED) {
                nexState = EstimateAppraisalEnum.CANCELED.getValue();

            } else if (state == EOStateEnum.SIGNING) {
                nexState = EstimateAppraisalEnum.PENDING.getValue();

            } else if (state == EOStateEnum.RETURNED) {
                nexState = EstimateAppraisalEnum.REJECTED.getValue();

            } else if (state == EOStateEnum.DRAFT) {
                nexState = EstimateAppraisalEnum.RECALL.getValue();

            } else {
                // policyState = null;
            }
            if (nexState != null) {
                EaStateCommand eaState = EaStateCommand.builder().nextState(nexState).build();
                StaticContextAccessor.getBean(EstimateAppraisalService.class).changeState(
                        companyId, null, estimateAppraisal.getId(), eaState);

                // check estimate team
                if (!estimateAppraisal.getPrNumber().isEmpty()) {
                    StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateProcessByEstimateAppraisal(
                            companyId, nexState, estimateAppraisal.getPrNumber());
                }
            }
        }
        // BiddingPackageLetter
        else if (Objects.equals(refType, BiddingPackageLetter.class.getSimpleName())) {
            BiddingPackageLetter biddingPackageLetter = biddingPackageLetterRepository.findById(refId)
                    .orElseThrow(() -> new BsrException(400, "not-found"));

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
                StaticContextAccessor.getBean(BiddingPackageLetterService.class).changeState(
                        companyId, null, biddingPackageLetter.getId(), eaState);

            }
        }
        // RequestForQuotation
        else if (Objects.equals(refType, RequestForQuotation.class.getSimpleName())) {
            RequestForQuotation requestForQuotation = requestForQuotationRepository.findById(refId)
                    .orElseThrow(() -> new BsrException(400, "not-found"));

            String nexState = null;
            if (state == EOStateEnum.APPROVED) {
                // check if isValid = yes (in history)
                if (Objects.equals(requestForQuotation.getEvaluationResult(), CommonStateEnum.YES.getValue()))
                    nexState = RequestForQuotationEnum.SENT_QUOTE_VALID.getValue();
                else
                    nexState = RequestForQuotationEnum.SENT_QUOTE_INVALID.getValue();

            } else if (state == EOStateEnum.REJECTED) {
                nexState = RequestForQuotationEnum.REJECT.getValue();

            } else if (state == EOStateEnum.CANCELED) {
                nexState = RequestForQuotationEnum.CANCELED.getValue();

            } else if (state == EOStateEnum.SIGNING) {
//                nexState = RequestForQuotationEnum.PENDING.getValue();

            } else if (state == EOStateEnum.RETURNED) {
                nexState = RequestForQuotationEnum.RECALL.getValue();

            } else if (state == EOStateEnum.DRAFT) {
                nexState = RequestForQuotationEnum.RECALL.getValue();

            } else {
                // policyState = null;
            }
            if (nexState != null) {
                StaticContextAccessor.getBean(RequestForQuotationService.class).changeState(
                        companyId, null, requestForQuotation.getId(), nexState);

            }
        }
        // BiddingDocument
        else if (Objects.equals(refType, BiddingDocument.class.getSimpleName())) {
            // nothing
            BiddingDocument biddingDocument = StaticContextAccessor.getBean(BiddingDocumentRepository.class)
                    .findById(refId).orElseThrow(() -> new BsrException(400, "not-found"));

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
                StaticContextAccessor.getBean(BiddingDocumentService.class).changeStateBiddingDocument(
                        companyId, null, biddingDocument.getId(), nexState);

            }
        }
        // BidsOpenReport
        else if (Objects.equals(refType, BidsOpenReport.class.getSimpleName())) {
            // nothing
            BidsOpenReport bidsOpenReport = StaticContextAccessor.getBean(BidsOpenReportRepository.class)
                    .findById(refId).orElseThrow(() -> new BsrException(400, "not-found"));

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
                StaticContextAccessor.getBean(BidsOpenReportService.class).changeState(
                        companyId, null, bidsOpenReport.getId(), eaState);

            }
        }
        // BiddingPackage
        else if (Objects.equals(refType, BiddingPackage.class.getSimpleName())) {

            HashMap<String, String> refObjects = new HashMap<>();
            docs.forEach(item -> {
                if (!Objects.equals(item.getState(), EOStateEnum.APPROVED.getValue())) {
                    refObjects.put(item.getRefType(), item.getRefId());
                }
            });

            // vòng loop
            for (String _refType : refObjects.keySet()) {
                updateRefState(companyId, _refType, refObjects.get(_refType), state, docs);
            }
        }
        // BiddingPackage
        else if (List.of("BiddingPackageQA_HSDT", "BiddingPackageQA").contains(refType)) {
            String nexState = null;
            if (state == EOStateEnum.APPROVED) {
                nexState = ClarifyDocumentEnum.APPROVED.getValue();

            } else if (state == EOStateEnum.REJECTED) {
                nexState = ClarifyDocumentEnum.CANCELED_EOFFICE.getValue();

            } else if (state == EOStateEnum.CANCELED) {
                nexState = ClarifyDocumentEnum.CANCELED_EOFFICE.getValue();

            } else if (state == EOStateEnum.SIGNING) {
                nexState = ClarifyDocumentEnum.SIGNING.getValue();

            } else if (state == EOStateEnum.RETURNED) {
                nexState = ClarifyDocumentEnum.REJECT.getValue();

            } else if (state == EOStateEnum.DRAFT) {
                nexState = ClarifyDocumentEnum.REJECT.getValue();

            } else {
                // policyState = null;
            }
            if (nexState != null) {
                Set<String> contentFileIds = new HashSet<>();
                for (Document doc: docs) {
                    contentFileIds.add(doc.getContentId());
                }
                if (contentFileIds.size() > 0) {
                    StaticContextAccessor.getBean(ClarifyBiddingDocumentService.class).changeStateByContentFile(
                            companyId, null, contentFileIds, nexState);
                }
            }
        }
        // BiddingPackage
        else if (Objects.equals(refType, BidOpenRequestReport.class.getSimpleName())) {

            BidOpenRequestReport bidOpenRequestReport = StaticContextAccessor.getBean(BoRequestReportRepository.class)
                    .findById(refId).orElseThrow(() -> new BsrException(400, "not-found"));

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
//                nexState = BoRequestReportStateEnum.RETRIEVE;

            } else {
                // nexState = null;
            }
            if (nexState != null) {
                StaticContextAccessor.getBean(BoRequestReportService.class).changeState(
                        companyId, null, bidOpenRequestReport.getId(), nexState);

            }
        }
        else {
            throw new BsrException(500, "refType-not-found");
        }
    }

    private Boolean checkExistDocument(String refType, List<Document> documents) {
        for (Document doc: documents) {
            if (Objects.equals(doc.getRefType(), refType)) {
                return true;
            }
        }
        return false;
    }
    private Boolean checkExistDocument(String refType, String type, List<Document> documents) {
        for (Document doc: documents) {
            if (Objects.equals(doc.getRefType(), refType) && Objects.equals(doc.getType(), type)) {
                return true;
            }
        }
        return false;
    }

    private void validateBeforSign(String refType, String refId, List<Document> documents) {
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
            if (conditions.size() > 0) throw new BsrException(500, "not_enough_document_type");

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
            BiddingPackage biddingPackage = biddingPackageRepository.findByCodeAndStatus(refId, Constants.ENTITY_ACTIVE).orElseThrow(() -> new BsrException(400, "not-found"));
            if (Arrays.asList(
                    BiddingTypeEnum.DOMESTIC_OPEN_BIDDING.name(),
                    BiddingTypeEnum.INTERNATIONAL_OPEN_BIDDING.name(),
                    BiddingTypeEnum.DOMESTIC_LIMITED_BIDDING.name(),
                    BiddingTypeEnum.INTERNATIONAL_LIMITED_BIDDING.name()
                    ).contains(biddingPackage.getBiddingType())) {
                // KH LCNT, HSMT, báo cáo thẩm định HSMT (đã ký, nếu có), Báo cáo thẩm định dự toán (đã ký, nếu có).
                if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents) ||
                        !checkExistDocument(BiddingDocument.class.getSimpleName(), documents)) {
                    throw new BsrException(500, "not_enough_document_type");
                }

            } else if (Arrays.asList(
                    BiddingTypeEnum.DOMESTIC_NORMAL_COMPETITIVE_OFFER.name(),
                    BiddingTypeEnum.REGULAR_FOREIGN_COMPETITIVE_OFFER.name(),
                    BiddingTypeEnum.DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER.name(),
                    BiddingTypeEnum.INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER.name()
            ).contains(biddingPackage.getBiddingType())) {
                // Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT, HSYC
                if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents) ||
                        !checkExistDocument(BiddingDocument.class.getSimpleName(), documents)) {
                    throw new BsrException(500, "not_enough_document_type");
                }

            } else if (Arrays.asList(
                    BiddingTypeEnum.DIRECT_PURCHASE.name(),
                    BiddingTypeEnum.DIRECT_NEGOTIATE.name(),
                    BiddingTypeEnum.SIGN_CONTRACT_UNDER_FRAMEWORK_AGREEMENT.name()
            ).contains(biddingPackage.getBiddingType())) {
                // Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT.
                if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents)) {
                    throw new BsrException(500, "not_enough_document_type");
                }

            } else if (Arrays.asList(
                    BiddingTypeEnum.APPOINTING_DOMESTIC_CONTRACTOR.name(),
                    BiddingTypeEnum.APPOINTING_FOREIGN_CONTRACTOR.name()
            ).contains(biddingPackage.getBiddingType())) {
                // Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT, HSYC, Báo cáo thẩm định dự toán (đã ký, nếu có)
                if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents) ||
                        !checkExistDocument(BiddingDocument.class.getSimpleName(), documents)) {
                    throw new BsrException(500, "not_enough_document_type");
                }
                // @@@TODO: fix sau do ko rõ 1 PR thượng khẩn thì Package có thượng khẩn ko ???
                // *Nếu gói thầu có chứa đơn hàng thượng khẩn thì không cần làm HSYC

            } else if (Objects.equals(BiddingTypeEnum.EXTENSION_AND_ADDITIONAL_CONTRACT.name(), biddingPackage.getBiddingType())) {
                // Các tài liệu trình ký sau khi xuất biểu mẫu: KH LCNT, Báo cáo thẩm định dự toán (đã ký, nếu có).
                if (!checkExistDocument(VendorSelectionPlan.class.getSimpleName(), documents)) {
                    throw new BsrException(500, "not_enough_document_type");
                }

            } else {
                //throw new BsrException(500, "bidding_package_not_available");
            }
        }
    }

    private void updateRefState(Long companyId, String refType, String refId, EOStateEnum state, List<Document> docs) {
        this.updateRefState(companyId, refType, refId, state, null, docs);
    }

    private void updateDocumentState(List<Document> docs, EOStateEnum state, ReceiveEOfficeCommand documentAction){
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
            doc.setState(state.getValue());
            doc.setPayload(finalPlayload);
            doc.setCode(documentAction.getSymbol());

            // downfile --> không down ở sv này, do chỉ mở kết nối ở event.
            ReceiveEOfficeItemCommand file = documentAction.findFileById(doc.getId());
            if (file != null) {
                doc.setRef(file.getFileUrl());
                doc.setName(file.getFileName());
            }
        });

        // save to document result
        // BeanUtils.copyProperties(update, entity, new String[]{"companyId", "createBy", "createDate", "modifiedDate", "version", "id"});

        repository.saveAll(docs);
    }

    /**
     * send to E-Office
     * @param documentAction
     * @return
     */
    @Transactional
    public HashMap<String, String> sign(Long companyId, String uid, DocumentActionCommand documentAction) {
        HashMap<String, String> result = new HashMap<>();

        if (documentAction.getDocuments().size() == 0) {
            throw new BsrException(400, "document-not-found");
        }

        // if has not document to sign, raise error
        List<DocumentItemCommand> signDocuments = documentAction.getDocuments().stream().filter(
                DocumentItemCommand::getSignRequired).collect(Collectors.toList());
        if (signDocuments.isEmpty()) {
            throw new BsrException(400, "not-yet-choice-document-to-sign");
        }

        String eoSession = StringGeneratorUtils.getUUID();

        List<PushEOfficeItemCommand> files = new ArrayList<>();
        List<Document> documents = new ArrayList<>();

        documentAction.getDocuments().forEach(item -> {
            Document doc;
            if (item.getId() != null) {
                doc = repository.findById(item.getId()).orElseThrow(() -> new BsrException(400, "document-not-found"));
            } else {
                doc = repository.findByRefTypeAndRefIdAndContentTypeAndContentIdAndTypeAndStatus(
                        documentAction.getRefType(), documentAction.getRefId(), item.getContentType(), item.getContentId(),
                        item.getType(), Constants.ENTITY_ACTIVE).orElse(
                            Document.builder()
                                    .companyId(companyId)
                                    .name(item.getName())
                                    .refType(documentAction.getRefType())
                                    .refId(documentAction.getRefId())
                                    .contentType(item.getContentType())
                                    .contentId(item.getContentId())
                                    .type(item.getType())
                                    .build());
            }

            doc.setSession(eoSession);

            String isSign = "FALSE";
            if (item.getSignRequired() && !Objects.equals(doc.getState(), EOStateEnum.APPROVED.getValue())) {
                doc.setState(DocumentStatusEnum.SIGNING.getValue());
                isSign = "TRUE";
            }
            doc = repository.save(doc);
            documents.add(doc);

            String fileLink = item.getFileLink();
            if (!StringFormat.isHttpOrHttpsUrl(item.getFileLink())) {
                fileLink = String.format("%s/file/preview/%s?cid=%d", storagePreviewPublicUrl, fileLink, companyId);
            }

            files.add(PushEOfficeItemCommand.builder()
                            .id(doc.getId())
                            .isSign(isSign)
                            .fileName(doc.getName())
                            .fileUrl(fileLink).build());

        });

        // Validate
        validateBeforSign(documentAction.getRefType(), documentAction.getRefId(), documents);

        PushEOfficeCommand eOfficePushCommand = PushEOfficeCommand.builder()
                .transactionId(eoSession)
                .serial(eoSession)
                .requester(documentAction.getRequester())
                .type(documentAction.getType())
                .title(documentAction.getTitle())
                .content(documentAction.getContent())
                .additions(documentAction.getAdditions())
                .files(files)
                .build();

        JsonObject payload = JsonObject.mapFrom(eOfficePushCommand);

        // save to history
        RequestHistory requestHistory = RequestHistory.builder()
                .id(eoSession)
                .companyId(companyId)
                .requester(uid)
                .refId(documentAction.getRefId())
                .refType(documentAction.getRefType())
                .type(RequestHistoryTypeEnum.SIGN_EOFFICE.getValue())
                .state(RequestHistoryStateEnum.IN_PROGRESS.getValue())
                .requestContent(payload.toString()).build();
        StaticContextAccessor.getBean(RequestHistoryRepository.class).save(requestHistory);

        try {
            push.pushData(companyId, uid, "vi", payload, "/eprocure-to-sap/push-eoffice");
            updateRefState(companyId, documentAction.getRefType(), documentAction.getRefId(), EOStateEnum.SIGNING, documents);

        } catch (Exception ex) {
            throw new BsrException(400, ex.getMessage());
        }

        result.put("result", "push to EO success");

        return result;
    }

    /**
     * update data from eoffice
     * @param companyId
     * @param uid
     * @param documentAction
     * @return
     */
    @Transactional
    public HashMap<String, String> receiveEOffice(Long companyId, String uid, ReceiveEOfficeCommand documentAction) {
        log.info("[Debug - begin] eofficeSignOff=" + documentAction.toString());

        HashMap<String, String> result = new HashMap<>();
        String eoSession = documentAction.getDocumentNo();

        RequestHistory requestHistory = StaticContextAccessor.getBean(RequestHistoryRepository.class).findById(eoSession)
                .orElseThrow(() -> new BsrException(400, "session-eoffice-not-match"));

        List<Document> docs = repository.findBySessionAndStateAndStatus(
                eoSession, DocumentStatusEnum.SIGNING.getValue(), Constants.ENTITY_ACTIVE);

        EOStateEnum state = EOStateEnum.of(documentAction.getStatus());
        switch (Objects.requireNonNull(state)) {
            case APPROVED:
                log.info("[Debug - APPROVED] =" + documentAction.getFiles().toString());
                try {
                    if (documentAction.getFiles().isEmpty()) {
                        throw new BsrException(400, "file is empty");
                    }
                    if (docs.size() != documentAction.getFiles().size()) {
                        throw new BsrException(400, "count_of_files_not_enough");
                    }
                    this.updateRefState(companyId, requestHistory.getRefType(), requestHistory.getRefId(), state, docs);
                    this.updateDocumentState(docs, state, documentAction);
                } catch (Exception ex) {
                    log.error(ex.getMessage());
                }
                break;
            case RETURNED:
            case REJECTED:
            case CANCELED:
            case DRAFT:
                log.info("[Debug - other] =" + state);
                this.updateRefState(companyId, requestHistory.getRefType(), requestHistory.getRefId(), state, documentAction.getReason(), docs);
                this.updateDocumentState(docs, state, documentAction);
                break;
            case SIGNING:
                // inProcessing
                break;
            default:
                log.info("");
        }

        requestHistory.setState(state.getValue());
        requestHistory.setResponder(uid);
        requestHistory.mapResponseContent(JsonObject.mapFrom(documentAction).toString());
        requestHistory.adjustEOfficeStep(documentAction);
        StaticContextAccessor.getBean(RequestHistoryRepository.class).save(requestHistory);

        return result;
    }

    public List<DocumentDto> getForPortal(Long cid, String refType, String refId) {
        List<String> refTypes = Arrays.asList("BiddingPackageLetter", "BiddingDocument", "BiddingPackageQA", "BiddingPackageQA_HSDT");
        List<Document> docs = repository.findByBiddingPackageCodeAndStatusForPortal(refId, refTypes, Constants.ENTITY_ACTIVE);
        return MapperUtils.map(docs, DocumentDto.class);
    }

    public List<DocumentDto> submitBiddingPackageDocument(Long cid, Set<String> ids) {
        List<Document> docs = repository.findByIdIn(ids);
        // check enough type of document
        for(Document doc: docs) {
            doc.setState(DocumentStatusEnum.ATTENDED.getValue());
        }
        docs = repository.saveAll(docs);

        return MapperUtils.map(docs, DocumentDto.class);
    }

    public List<DocumentDto> getForPortalByDocType(Long cid, String refType, String refId, String createBy, List<String> docTypes) {
//        List<String> refTypes = Arrays.asList("BiddingPackageLetter", "BiddingDocument");

        if(docTypes == null || docTypes.isEmpty()){
            docTypes = null;
        }

        List<Document> docs = repository.findByBiddingPackageCodeAndStatusForPortalSubmited(refId, createBy, docTypes, Constants.ENTITY_ACTIVE);
        return MapperUtils.map(docs, DocumentDto.class);
    }
}

