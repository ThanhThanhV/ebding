package com.xdp.service;

import com.xdp.dto.PaymentProposalModelDto;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.Invoice;
import com.xdp.model.PaymentProposalModel;
import com.xdp.repository.PaymentProposalRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.lib.utils.Constants.ENTITY_ACTIVE;

@Service
public class PaymentProposalService extends BaseService<PaymentProposalModel, Long, PaymentProposalRepository> {

    private final WorkflowService workflowService;
    private final PaymentProposalRepository paymentProposalRepository;

    public PaymentProposalService(PaymentProposalRepository paymentProposalRepository,
                                  WorkflowService workflowService) {
        super(paymentProposalRepository);
        this.workflowService = workflowService;
        this.paymentProposalRepository = paymentProposalRepository;
    }

    @Transactional
    public PaymentProposalModel create(Long companyId, String actorId, PaymentProposalModel payload) {
        payload.setCompanyId(companyId);
        payload.setCreateBy(actorId);
        payload.setState("PENDING");
        PaymentProposalModel saved = repository.save(payload);
        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                PaymentProposalModel.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = com.xdp.utils.MapUtils.processMapperData(JsonObject.mapFrom(saved).getMap());

        workflowService.startRequest(
                RequestContext.of(companyId, actorId),
                saved.getId(),
                entityName,
                entityName,
                saved.getRequest_code(),
                variables
        );
        return saved;
    }

    public PaymentProposalModelDto getById(Long companyId, Long id) {
        PaymentProposalModel paymentProposalModel = paymentProposalRepository.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đề nghị thanh toán id: " + id));
        PaymentProposalModelDto dto = MapperUtils.map(paymentProposalModel, PaymentProposalModelDto.class);
        dto.buildConfigWorkflow();
        return dto;
    }

    @Transactional
    public PaymentProposalModel update(Long companyId, String actorId, Long id, PaymentProposalModel payload) {
        PaymentProposalModel entity = paymentProposalRepository.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đề nghị thanh toán id: " + id));
        entity.setRequest_name(payload.getRequest_name());
        entity.setReference_number(payload.getReference_number());
        entity.setSupplier_name(payload.getSupplier_name());
        entity.setPayment_terms(payload.getPayment_terms());
        entity.setDue_date_base(payload.getDue_date_base());
        entity.setDue_date(payload.getDue_date());
        entity.setCurrency_code(payload.getCurrency_code());
        entity.setExchange_rate(payload.getExchange_rate());
        entity.setDescription(payload.getDescription());
        entity.setTerm(payload.getTerm());
        entity.setUpdateBy(actorId);
        return repository.save(entity);
    }

    public List<PaymentProposalModel> list(Long companyId, String actorId) {
        List<PaymentProposalModel> paymentProposalModels = repository.findAll();

        return paymentProposalModels;
    }

    public List<PaymentProposalModel> listCondition(Long companyId, String requestCode, String create_dt_from, String create_dt_to) {
        List<PaymentProposalModel> paymentProposalModels = repository.findByCondition(companyId, requestCode, create_dt_from, create_dt_to);

        return paymentProposalModels;
    }


    // ===== Workflow callbacks =====

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "APPROVED", req);
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "REJECTED", req);
    }

    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "PENDING", req);
    }

    public void syncInit(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "INIT", req);
    }

    public void syncCancel(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, "CANCELED", req);
    }

    @Transactional
    protected void syncStage(Long cid, String stage, Map<String, Object> req) {
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("processInstanceId không tồn tại");
        }
        Long processInstanceId = Long.parseLong(req.get("processInstanceId").toString());
        PaymentProposalModel entity = paymentProposalRepository
                .findByCompanyIdAndStatusAndId(cid, ENTITY_ACTIVE, processInstanceId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đề nghị thanh toán với processInstanceId: " + processInstanceId));
        entity.setState(stage);
        if ("CANCELED".equals(stage)) entity.setProcessInstanceId(null);
        repository.save(entity);
    }

    public String delete(String uid, Long id) {
        Optional<PaymentProposalModel> paymentProposalModelOptional = repository.findById(id);
        PaymentProposalModel paymentProposalModel;
        if (paymentProposalModelOptional.isEmpty()) {
            throw new BusinessException("");
        } else {
            paymentProposalModel = paymentProposalModelOptional.get();
        }
        paymentProposalModel.setStatus(Constants.ENTITY_INACTIVE);
        paymentProposalModel.setUpdateBy(uid);
        paymentProposalModel.setModifiedDate(Instant.now());
        repository.save(paymentProposalModel);


        return "Success";
    }

}
