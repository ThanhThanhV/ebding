package com.xdp.service;

import com.xdp.command.EvaluationFormV2Command;
import com.xdp.dto.EvaluationVendorProcessDto;
import com.xdp.dto.EvaluationVendorProcessSearchDto;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.model.EvaluationFormV2;
import com.xdp.model.EvaluationVendorProcess;
import com.xdp.repository.EvaluationVendorProcessRepo;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.CommonState;
import com.xdp.utils.enums.EvaluationType;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EvaluationVendorProcessService {
    private final EvaluationVendorProcessRepo repo;
    private final EvaluationFormV2Service evaluationFormV2Service;
    private final WorkflowService workflowService;

    public EvaluationVendorProcessDto detail(Long id, Long cid, String uid) {
        EvaluationVendorProcess evaluationVendorProcess = repo.findById(id).orElseThrow(() -> new BusinessException("Not found"));

        EvaluationVendorProcessDto evaluationVendorProcessDto = EvaluationVendorProcess.toDTO(evaluationVendorProcess);

        // lấy bộ tiêu chí gắn với hồ sơ
        List<EvaluationFormV2Command> evaluationFormV2Commands = new ArrayList<>();
        List<EvaluationFormV2> evaluationFormV2List = evaluationFormV2Service.getEvaluationFormByRefId(cid, evaluationVendorProcess.getId());
        evaluationFormV2List.forEach(evaluationFormV2 -> {
            EvaluationFormV2Command cmd = evaluationFormV2Service.getDetailByEvaluationFormV2Id(cid, evaluationFormV2.getId());
            evaluationFormV2Commands.add(cmd);
        });
        evaluationVendorProcessDto.setEvaluationForm(evaluationFormV2Commands);
        evaluationVendorProcessDto.buildConfigWorkflow();
        return evaluationVendorProcessDto;

    }

    public Page<EvaluationVendorProcessDto> search(EvaluationVendorProcessSearchDto payload, Long cid, String uid, Pageable pageable) {
        String query = payload.getQuery() == null ? "#" : payload.getQuery();
        List<EvaluationType> types = new ArrayList<>();
        if (payload.getEvaluationType() == null || payload.getEvaluationType().isEmpty()) {
            types = null;
        } else {
            types = payload.getEvaluationType().stream().map(EvaluationType::fromCodeToValue).toList();
        }
        return repo.search(cid, query, payload.getState(), types, pageable).map(EvaluationVendorProcess::toDTO);
    }


    public void validateInput(EvaluationVendorProcessDto payload) {
        if (payload.getCode() == null || payload.getCode().isEmpty()) {
            throw new BusinessException("evaluation_vendor_code_not_null");
        }
        if (payload.getVendorId() == null || payload.getVendorId().isEmpty()) {
            throw new BusinessException("vendor_not_null");
        }
        if (payload.getEvaluationType() == null) {
            throw new BusinessException("evaluation_type_not_null");
        } else {
            EvaluationType typeInput = EvaluationType.fromCodeToValue(payload.getEvaluationType());
            if (typeInput != EvaluationType.SUPPLIER_DURING_CONTRACT && typeInput != EvaluationType.SUPPLIER_AFTER_ACCEPTANCE) {
                throw new BusinessException("evaluation_type_not_true");
            }
        }


        if (payload.getProjectId() == null) {
            throw new BusinessException("project_not_null");
        }
        if (payload.getPeriod() == null || payload.getPeriod().isEmpty()) {
            throw new BusinessException("period_not_null");
        }
        if (payload.getEvaluationForm() == null) {
            throw new BusinessException("evaluation_form_not_null");
        }
    }

    private String generateCode() {
        long now = Instant.now().toEpochMilli();
        return "ĐGNCC_" + now;
    }
    public Long create(EvaluationVendorProcessDto payload, Long cid, String uid) {
        payload.setCode(generateCode());
        validateInput(payload);
        EvaluationVendorProcess evaluationVendorProcess = EvaluationVendorProcess.of(cid, uid, payload);
        evaluationVendorProcess = repo.save(evaluationVendorProcess);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                EvaluationVendorProcess.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(evaluationVendorProcess).getMap());
        workflowService.startRequest(RequestContext.of(cid, uid), evaluationVendorProcess.getId(), entityName, entityName, evaluationVendorProcess.getName(), variables);

//        evaluationFormV2Service.createForm(cid, uid, evaluationVendorProcess.getId(), payload.getEvaluationForm(),null);
        return evaluationVendorProcess.getId();
    }

    //
    public EvaluationVendorProcess update(Long id, EvaluationVendorProcessDto payload, Long cid, String uid) {
        validateInput(payload);
        // 1️⃣ Tìm EvaluationVendorProcess theo ID
        EvaluationVendorProcess existed = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));

        // 2️⃣ Cập nhật thông tin chính của EvaluationVendorProcess
        existed.setVendorId(payload.getVendorId());
        existed.setEvaluationType(EvaluationType.fromCodeToValue(payload.getEvaluationType()));
        existed.setPeriod(payload.getPeriod());
        existed.setProjectId(payload.getProjectId());
        existed.setType(payload.getType());
        existed.setState(payload.getState());
        existed.setStatus(payload.getStatus());
        existed.setReviewGroupId(payload.getReviewGroupId());

        evaluationFormV2Service.deleteForm(cid, existed.getId());
//        evaluationFormV2Service.createForm(cid, uid, existed.getId(), payload.getEvaluationForm(),null);

        // 7️⃣ Lưu EvaluationVendorProcess sau khi cập nhật
        return repo.save(existed);
    }

    //WorkFlowProcess
    public void syncWaiting(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.AWAITING_APPROVAL.getCode(), req); //
    }

    public void syncReject(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.REJECT.getCode(), req); // từ chối
    }

    public void syncApprove(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.APPROVED.getCode(), req); // 3 phê duyệt
    }

    public void syncInit(Long cid, String uid, Map<String, Object> req) {
        syncStage(cid, uid, CommonState.INIT.getCode(), req); // 3 phê duyệt
    }

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        EvaluationVendorProcess pr = repo.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new EvaluationVendorProcess());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setState(stage);
        repo.save(pr);
    }

}
