package com.xdp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.xdp.bsr.exception.BsrException;
import com.xdp.bsrlib.utils.enums.DocumentTypeEnum;
import com.xdp.command.*;
import com.xdp.dto.DocumentDto;
import com.xdp.dto.PolicyAndDeployNoticeDto;
import com.xdp.event.PolicyAnDeployEvent;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;


@Service
@Log4j2
public class DocumentService extends BaseService<Document, String, DocumentRepository> implements Loggable {

    @Value("${nspace.externService.storage.previewUri:https://api.xdp.vn/xdp/storage}")
    public String storagePreviewPublicUrl;

    private final PushToSap push;
    private PolicyAndDeployService policyAndDeployService;
    private DeploymentTeamRepository deploymentTeamRepository;
    private PolicyAndDeployRepository policyAndDeployRepository;
    private VendorSelectionPlanRepository vendorSelectionPlanRepository;
    private VendorSelectionPlanService vendorSelectionPlanService;

    private AppraisalBiddingDocumentRepository appraisalBiddingDocumentRepository;
    private AppraisalBiddingDocumentService appraisalBiddingDocumentService;
    private EstimateAppraisalRepository estimateAppraisalRepository;
    private EstimateAppraisalService estimateAppraisalService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageLetterRepository biddingPackageLetterRepository;
    private final BiddingPackageLetterService biddingPackageLetterService;
    private final RequestForQuotationRepository requestForQuotationRepository;
    public DocumentService(DocumentRepository repository, PushToSap _push,
                           PolicyAndDeployService _policyAndDeployService,
                           ApplicationEventPublisher _applicationEventPublisher,
                           PolicyAndDeployRepository _policyAndDeployRepository,
                           VendorSelectionPlanService _vendorSelectionPlanService,
                           AppraisalBiddingDocumentRepository _appraisalBiddingDocumentRepository,
                           AppraisalBiddingDocumentService _appraisalBiddingDocumentService,
                           EstimateAppraisalRepository _estimateAppraisalRepository,
                           EstimateAppraisalService _estimateAppraisalService,
                           DeploymentTeamRepository _deploymentTeamRepository,
                           VendorSelectionPlanRepository _vendorSelectionPlanRepository,
                           BiddingPackageRepository biddingPackageRepository,
                           BiddingPackageLetterRepository _biddingPackageLetterRepository,
                           BiddingPackageLetterService biddingPackageLetterService, RequestForQuotationRepository requestForQuotationRepository) {
        super(repository);
        this.push = _push;
        this.policyAndDeployService = _policyAndDeployService;
        this.policyAndDeployRepository = _policyAndDeployRepository;
        this.vendorSelectionPlanRepository = _vendorSelectionPlanRepository;
        this.vendorSelectionPlanService = _vendorSelectionPlanService;
        this.applicationEventPublisher = _applicationEventPublisher;
        this.appraisalBiddingDocumentRepository = _appraisalBiddingDocumentRepository;
        this.appraisalBiddingDocumentService = _appraisalBiddingDocumentService;
        this.estimateAppraisalRepository = _estimateAppraisalRepository;
        this.estimateAppraisalService = _estimateAppraisalService;
        this.deploymentTeamRepository = _deploymentTeamRepository;
        this.biddingPackageRepository = biddingPackageRepository;
        this.biddingPackageLetterRepository = _biddingPackageLetterRepository;
        this.biddingPackageLetterService = biddingPackageLetterService;
        this.requestForQuotationRepository = requestForQuotationRepository;
    }

    public Document updateOrCreate(byte[] payload, String userId, Long companyId) {
        try {
//            Set<String> biddingPackageCode = new HashSet<>();
            JsonObject data = Buffer.buffer(payload).toJsonObject();
            Document entity = data.mapTo(Document.class);

            List<Document> exists = repository.findByRefTypeAndRefIdAndContentTypeAndContentIdAndTypeAndStatus(
                    entity.getRefType(), entity.getRefId(), entity.getContentType(), entity.getContentId(),
                    entity.getType(), Constants.ENTITY_ACTIVE
            );

//            if (entity.getBiddingPackageCode() != null) {
//                biddingPackageCode.add(String.format(";%s;", entity.getBiddingPackageCode()));
//            }

            if (exists.size() > 0) {
                entity = this.update(exists.get(0).getId(), payload, userId, companyId);

            } else {
                entity = this.create(payload, userId, companyId);
            }

            // update again package code
//            if (biddingPackageCode.size() > 0 && entity.getBiddingPackageCode() != null) {
//                biddingPackageCode.add()
//            }

            return entity;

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

    private void updateRefState(Long companyId, String refType, String refId, EOStateEnum state, String reason) {
        // chủ trương & tổ triển khai
        // PolicyAndDeploy
        if (Objects.equals(refType, PolicyAndDeploy.class.getSimpleName())) {
            Optional<PolicyAndDeploy> policyAndDeploys = policyAndDeployRepository.findById(refId);

            if (policyAndDeploys.isEmpty()) {
                log.error(refType + " not found id = " + refId);
                throw new BsrException(400, "not-found");
            }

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
                policyAndDeployService.changeStatePolicyAndDeploy(
                        companyId, null, policyAndDeploys.get().getId(), nexState, reason);

                // check estimate team
                if (policyAndDeploys.get().getPrNumber() != null) {
                    Set<String> prNumbers = Arrays.stream(policyAndDeploys.get().getPrNumber().split(","))
                            .collect(Collectors.toSet());
                    StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateCostEstimateProcessV2(
                            companyId, nexState, prNumbers);
                } else {
                    // nếu tạo tổ thỉ kiểm tra danh sách nhân viên
                    List<PolicyDeployAndTeam> members = deploymentTeamRepository.getAllWhereCreateFromPR(policyAndDeploys.get().getId());
                    if (members.size() > 0) {
                        Set<String> prNumbers = Arrays.stream(members.get(0).getPrNumber().split(","))
                                .collect(Collectors.toSet());
                        StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateCostEstimateProcessV2(
                                companyId, nexState, prNumbers);
                    }
                }

                // send notification to team group -> event
                PolicyAndDeployNoticeDto data = PolicyAndDeployNoticeDto.builder()
                        .id(policyAndDeploys.get().getId())
                        .state(nexState)
                        .companyId(companyId)
                        .build();
                applicationEventPublisher.publishEvent(new PolicyAnDeployEvent(companyId, data));
            }
        }
        // VendorSelectionPlan
        else if (Objects.equals(refType, VendorSelectionPlan.class.getSimpleName())) {
            Optional<VendorSelectionPlan> vendorSelectionPlans = vendorSelectionPlanRepository.findById(refId);

            if (vendorSelectionPlans.isEmpty()) {
                log.error(refType + " not found id = " + refId);
                throw new BsrException(400, "not-found");
            }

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
                vendorSelectionPlanService.changeState(companyId, null, refId, nexState, null);
            }

        }
        // AppraisalBiddingDocument
        else if (Objects.equals(refType, AppraisalBiddingDocument.class.getSimpleName())) {
            Optional<AppraisalBiddingDocument> appraisalBiddingDocument = appraisalBiddingDocumentRepository.findById(refId);

            if (appraisalBiddingDocument.isEmpty()) {
                log.error(refType + " not found id = " + refId);
                throw new BsrException(400, "not-found");
            }

            String nexState = null;
            if (state == EOStateEnum.APPROVED) {
                if (Objects.equals(appraisalBiddingDocument.get().getAccept(), "true")) {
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
                appraisalBiddingDocumentService.changeState(
                        companyId, null, appraisalBiddingDocument.get().getId(), nexState);
            }
        }
        // EstimateAppraisal
        else if (Objects.equals(refType, EstimateAppraisal.class.getSimpleName())) {
            Optional<EstimateAppraisal> estimateAppraisal = estimateAppraisalRepository.findById(refId);

            if (estimateAppraisal.isEmpty()) {
                log.error(refType + " not found id = " + refId);
                throw new BsrException(400, "not-found");
            }

            String nexState = null;
            if (state == EOStateEnum.APPROVED) {
                if (Objects.equals(estimateAppraisal.get().getEvaluationResult(), "validEstimate")) {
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
                estimateAppraisalService.changeState(
                        companyId, null, estimateAppraisal.get().getId(), eaState);

                // check estimate team
                if (!estimateAppraisal.get().getPrNumber().isEmpty()) {
                    StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateProcessByEstimateAppraisal(
                            companyId, nexState, estimateAppraisal.get().getPrNumber());
                }
            }
        }
        // EstimateAppraisal
        else if (Objects.equals(refType, BiddingPackageLetter.class.getSimpleName())) {
            Optional<BiddingPackageLetter> biddingPackageLetter = biddingPackageLetterRepository.findById(refId);

            if (biddingPackageLetter.isEmpty()) {
                log.error(refType + " not found id = " + refId);
                throw new BsrException(400, "not-found");
            }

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
                biddingPackageLetterService.changeState(
                        companyId, null, biddingPackageLetter.get().getId(), eaState);

            }
        }
        // RequestForQuotation
        else if (Objects.equals(refType, RequestForQuotation.class.getSimpleName())) {
            Optional<RequestForQuotation> requestForQuotation = requestForQuotationRepository.findById(refId);

            if (requestForQuotation.isEmpty()) {
                log.error(refType + " not found id = " + refId);
                throw new BsrException(400, "not-found");
            }

            String nexState = null;
            if (state == EOStateEnum.APPROVED) {
                // check if isValid = yes (in history)
                nexState = RequestForQuotationEnum.SENT_QUOTE_VALID.getValue();
//                nexState = RequestForQuotationEnum.SENT_QUOTE_INVALID.getValue();

            } else if (state == EOStateEnum.REJECTED) {
                nexState = RequestForQuotationEnum.RECALL.getValue();

            } else if (state == EOStateEnum.CANCELED) {
                nexState = RequestForQuotationEnum.CANCELED.getValue();

            } else if (state == EOStateEnum.SIGNING) {
//                nexState = RequestForQuotationEnum.PENDING.getValue();

            } else if (state == EOStateEnum.RETURNED) {
//                nexState = RequestForQuotationEnum.REJECTED.getValue();

            } else if (state == EOStateEnum.DRAFT) {
                nexState = RequestForQuotationEnum.RECALL.getValue();

            } else {
                // policyState = null;
            }
            if (nexState != null) {
//                BpLetterStateCommand eaState = BpLetterStateCommand.builder().nextState(nexState).build();
//                biddingPackageLetterService.changeState(
//                        companyId, null, biddingPackageLetter.get().getId(), eaState);

            }
        }
        else {
            throw new BsrException(500, "refType-not-found");
        }
    }

    private void validateBeforSign(String refType, String refId, List<Document> documents) {
        // plan to select the vendor need both statement and decide documents
        if (Objects.equals(refType, VendorSelectionPlan.class.getSimpleName())) {
            // @@@TODO: need to add condition for Hồ Sơ Mời Thầu
            Set<String> conditions = new HashSet<String>(Arrays.asList(
                    DocumentTypeEnum.DOC_TYPE_STATEMENT.name(),
                    DocumentTypeEnum.DOC_TYPE_DECIDE.name()));

            documents.forEach(doc -> {
                if (!Objects.equals(doc.getState(), DocumentStatusEnum.REFERENCE.getValue())) {
                    conditions.remove(doc.getType());
                }
            });
            if (conditions.size() > 0) throw new BsrException(500, "not_enough_document_type");
        }
    }

    private void updateRefState(Long companyId, String refType, String refId, EOStateEnum state) {
        this.updateRefState(companyId, refType, refId, state, null);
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

            // downfile --> không down ở sv này, do chỉ mở kết nối ở event.

        });
        repository.saveAll(docs);

        // update step status in signing

        // down files if approval
        //        if (state == EOStateEnum.APPROVED) {
        //
        //        }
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
        String eoSession = StringGeneratorUtils.getUUID();

        List<PushEOfficeItemCommand> files = new ArrayList<>();
        List<Document> documents = new ArrayList<>();

        documentAction.getDocuments().forEach(item -> {
            Document doc = null;
            List<Document> docs = repository.findByRefTypeAndRefIdAndContentTypeAndContentIdAndTypeAndStatus(
                    documentAction.getRefType(), documentAction.getRefId(), item.getContentType(), item.getContentId(),
                    item.getType(), Constants.ENTITY_ACTIVE);

            if (docs.isEmpty()) {
                // create new item
                doc = Document.builder()
                        .companyId(companyId)
                        .name(item.getName())
                        .refType(documentAction.getRefType())
                        .refId(documentAction.getRefId())
                        .contentType(item.getContentType())
                        .contentId(item.getContentId())
                        .type(item.getType())
                        .build();
            } else {
                doc = docs.get(0);
            }
            doc.setSession(eoSession);

            String isSign = "FALSE";
            if (item.getSignRequired()) {
                doc.setState(DocumentStatusEnum.SIGNING.getValue());
                isSign = "TRUE";
            }
            else {
                doc.setState(DocumentStatusEnum.REFERENCE.getValue());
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
        updateRefState(companyId, documentAction.getRefType(), documentAction.getRefId(), EOStateEnum.SIGNING);

        // send to EO
        String transactionId = documentAction.getRefType() + "." + documentAction.getRefId() + "." + eoSession;

        PushEOfficeCommand eOfficePushCommand = PushEOfficeCommand.builder()
                .transactionId(transactionId)
                .serial(transactionId)
                .requester(documentAction.getRequester())
                .type(documentAction.getType())
                .title(documentAction.getTitle())
                .content(documentAction.getContent())
                .additions(documentAction.getAdditions())
                .files(files)
                .build();

        JsonObject payload = JsonObject.mapFrom(eOfficePushCommand);
        try {
            push.pushData(companyId, uid, "vi", payload, "/eprocure-to-sap/push-eoffice");
//            push.pushData(companyId, uid, "vi", payload, "/eprocure-to-sap/push-eoffice");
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
        String[] array = documentAction.getDocumentNo().split("\\.");
        String refType = array[0], refId = array[1], eoSession = array[2];

        List<Document> docs = repository.findBySessionAndStateAndStatus(
                eoSession, DocumentStatusEnum.SIGNING.getValue(), Constants.ENTITY_ACTIVE);

        EOStateEnum state = EOStateEnum.of(documentAction.getStatus());
        switch (state) {
            case APPROVED:
                log.info("[Debug - APPROVED] =" + documentAction.getFiles().toString());
                if (documentAction.getFiles().isEmpty()) {
                    throw new BsrException(400, "file is empty");
                }
                if (docs.size() != documentAction.getFiles().size()) {
                    throw new BsrException(400, "count_of_files_not_enough");
                }
                this.updateRefState(companyId, refType, refId, state);
                this.updateDocumentState(docs, state, documentAction);
                break;
            case RETURNED:
            case REJECTED:
            case CANCELED:
            case DRAFT:
                log.info("[Debug - other] =" + state);
                this.updateRefState(companyId, refType, refId, state, documentAction.getReason());
                this.updateDocumentState(docs, state, documentAction);
                break;
            case SIGNING:
                // inProcessing
                break;
            default:
                log.info("");
        }
        return result;
    }
}

