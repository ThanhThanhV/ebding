package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.xdp.bsr.exception.BsrException;
import com.xdp.bsrlib.utils.enums.DocumentTypeEnum;
import com.xdp.command.*;
import com.xdp.dto.DocumentDto;
import com.xdp.dto.PolicyAndDeployNoticeDto;
import com.xdp.event.BpDeleteEvent;
import com.xdp.event.PolicyAnDeployEvent;
import com.xdp.kafka.service.EventPublish;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.constant.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StringGeneratorUtils;
import com.xdp.utils.enums.*;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.print.Doc;
import java.io.BufferedInputStream;
import java.io.FileOutputStream;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Log4j2
public class DocumentService extends BaseService<Document, String, DocumentRepository> implements Loggable {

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
                           VendorSelectionPlanRepository _vendorSelectionPlanRepository) {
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
    }

    public Document updateOrCreate(byte[] payload, String userId, Long companyId) {
        try {
            JsonObject data = Buffer.buffer(payload).toJsonObject();
            Document newEntity = data.mapTo(Document.class);

            List<Document> exists = repository.findByRefTypeAndRefIdAndContentTypeAndContentIdAndTypeAndStatus(
                    newEntity.getRefType(), newEntity.getRefId(), newEntity.getContentType(), newEntity.getContentId(),
                    newEntity.getType(), Constants.ENTITY_ACTIVE
            );

            if (exists.size() > 0) {
                return this.update(exists.get(0).getId(), payload, userId, companyId);
            }

            return this.create(payload, userId, companyId);

        } catch (Exception ex) {
            throw new BsrException(500, ex.getMessage());
        }
    }

    public Page<DocumentDto> filterByRef(String refType, String refId, Pageable pageable) {
        Page<Document> docs =  repository.findByRefTypeAndRefIdAndStatus(refType, refId, Constants.ENTITY_ACTIVE, pageable);
        List<DocumentDto> dtos = MapperUtils.map(docs.getContent(), DocumentDto.class);
        return new PageImpl<>(dtos, pageable, docs.getTotalElements());
    }

    public Page<DocumentDto> filterSignedByRef(String refType, String refId, Pageable pageable) {
        Page<Document> docs =  repository.findSignedByRefTypeAndRefIdAndStatus(refType, refId, Constants.ENTITY_ACTIVE, pageable);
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
                nexState = Constants.REJECT;

            } else if (state == EOStateEnum.CANCELED) {
                nexState = Constants.CANCELED_EOFFICE;

            } else if (state == EOStateEnum.SIGNING) {
                nexState = Constants.PENDING;

            } else {
                // nexState = null;
            }
            policyAndDeployService.changeStatePolicyAndDeploy(
                    companyId, null, policyAndDeploys.get().getId(), nexState, reason);

            // check estimate team
            if (policyAndDeploys.get().getPrNumber() != null) {
//              TODO fix code
                List<String> prNumbers = Arrays.stream(policyAndDeploys.get().getPrNumber().split(","))
                        .collect(Collectors.toList());
                for(String item : prNumbers){
                    StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateCostEstimateProcess(
                            companyId, nexState, policyAndDeploys.get().getPrNumber());
                }
            } else {
                // nếu tạo tổ thỉ kiểm tra danh sách nhân viên
                List<PolicyDeployAndTeam> members = deploymentTeamRepository.getAllWhereCreateFromPR(policyAndDeploys.get().getId());
                if (members.size() > 0) {
//                    TODO fix code
                    List<String> prNumbers = Arrays.stream(members.get(0).getPrNumber().split(","))
                            .collect(Collectors.toList());
                    for(String item : prNumbers){
                        StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateCostEstimateProcess(
                                companyId, nexState, members.get(0).getPrNumber());
                    }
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

            } else {
                // policyState = null;
            }

            vendorSelectionPlanService.changeState(companyId, null, refId, nexState, null);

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
                nexState = Constants.REJECT;

            } else if (state == EOStateEnum.CANCELED) {
                nexState = Constants.CANCELED_EOFFICE;

            } else if (state == EOStateEnum.SIGNING) {
                nexState = Constants.PENDING;

            } else if (state == EOStateEnum.RETURNED) {
                nexState = Constants.RETRIEVE;

            } else {
                // policyState = null;
            }
            appraisalBiddingDocumentService.changeState(
                    companyId, null, appraisalBiddingDocument.get().getId(), nexState);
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
                nexState = EstimateAppraisalEnum.REJECTED.getValue();

            } else if (state == EOStateEnum.CANCELED) {
                nexState = EstimateAppraisalEnum.CANCELED.getValue();

            } else if (state == EOStateEnum.SIGNING) {
                nexState = EstimateAppraisalEnum.PENDING.getValue();

            } else if (state == EOStateEnum.RETURNED) {
                nexState = EstimateAppraisalEnum.RECALL.getValue();

            } else {
                // policyState = null;
            }
            EaStateCommand eaState = EaStateCommand.builder().nextState(nexState).build();
            estimateAppraisalService.changeState(
                    companyId, null, estimateAppraisal.get().getId(), eaState);

            // check estimate team
            if (!estimateAppraisal.get().getPrNumber().isEmpty()) {
                StaticContextAccessor.getBean(PurchaseRequisitionService.class).updateProcessByEstimateAppraisal(
                        companyId, nexState, estimateAppraisal.get().getPrNumber());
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

    private void updateDocumentState(List<Document> docs, String state, ReceiveEOfficeCommand documentAction){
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
            doc.setState(state);
            doc.setPayload(finalPlayload);
        });
        repository.saveAll(docs);
    }

    /**
     * send to E-Office
     * @param documentAction
     * @return
     */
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
                    item.getType(), Constants.ENTITY_ACTIVE
            );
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

            files.add(
                    PushEOfficeItemCommand.builder()
                        .isSign(isSign)
                        .fileName(doc.getName())
                        .fileUrl(item.getFileLink())
                        .build());

        });

        // Validate
        validateBeforSign(documentAction.getRefType(), documentAction.getRefId(), documents);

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
        // push.pushData(companyId, com.xdp.utils.constant.Constants.SYSTEM, "vi", payload, "/bsr-sync/eprocure-to-sap/push-eoffice");

        this.updateRefState(companyId, documentAction.getRefType(), documentAction.getRefId(), EOStateEnum.SIGNING);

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
        HashMap<String, String> result = new HashMap<>();
        String[] array = documentAction.getDocumentNo().split("\\.");
        String refType = array[0], refId = array[1], eoSession = array[2];

        List<Document> docs = repository.findByRefTypeAndRefIdAndSessionAndStateAndStatus(
                refType, refId, eoSession, DocumentStatusEnum.SIGNING.getValue(), Constants.ENTITY_ACTIVE
        );

        if (Objects.equals(documentAction.getState(), EOStateEnum.APPROVED.getValue()) && !documentAction.getFiles().isEmpty()) {
            // check file
            if (docs.size() != documentAction.getFiles().size()) {
                // @@@FIXME: count of files not enough
                throw new BsrException(500, "count_of_files_not_enough");
                // reject
//                this.updateRefState(companyId, refType, refId, EOStateEnum.REJECTED, documentAction.getReason());
                // update document state
//                this.updateDocumentState(docs, EOStateEnum.REJECTED.getValue(), documentAction);
            }
            else {
                this.updateRefState(companyId, refType, refId, EOStateEnum.APPROVED);
                // update document state
                this.updateDocumentState(docs, EOStateEnum.APPROVED.getValue(), documentAction);
                // down file, upload file
//                try (BufferedInputStream in = new BufferedInputStream(new URL(FILE_URL).openStream());
//                     FileOutputStream fileOutputStream = new FileOutputStream(FILE_NAME)) {
//                    byte dataBuffer[] = new byte[1024];
//                    int bytesRead;
//                    while ((bytesRead = in.read(dataBuffer, 0, 1024)) != -1) {
//                        fileOutputStream.write(dataBuffer, 0, bytesRead);
//                    }
//                } catch (IOException e) {
//                    // handle exception
//                }

            }
        }
        else {
            if (Objects.equals(documentAction.getState(), EOStateEnum.REJECTED.getValue())) {
                // reject or canceled
                this.updateRefState(companyId, refType, refId, EOStateEnum.REJECTED, documentAction.getReason());
                // update document state
                this.updateDocumentState(docs, EOStateEnum.REJECTED.getValue(), documentAction);
            }
            else {
                // reject or canceled
                this.updateRefState(companyId, refType, refId, EOStateEnum.CANCELED, documentAction.getReason());
                // update document state
                this.updateDocumentState(docs, EOStateEnum.CANCELED.getValue(), documentAction);
            }
        }
        return result;
    }
}

