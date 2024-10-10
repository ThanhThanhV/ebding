package com.xdp.service;

import com.xdp.dto.EvaluationDocumentProcessDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.DataProcessAutoCall;
import com.xdp.model.EvaluationDocumentProcess;
import com.xdp.model.ProcurementPlan;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.repository.EvaluationDocumentProcessRepository;
import com.xdp.utils.constant.Constants;
import com.xdp.workflow.sdk.service.WorkflowService;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EvaluationDocumentProcessService {
    private final EvaluationDocumentProcessRepository evaluationDocumentProcessRepository;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final WorkflowService workflowService;

    public EvaluationDocumentProcess create(Long cid, String uid, EvaluationDocumentProcessDto dto){
        var entity = new EvaluationDocumentProcess();
         MapperUtils.map(dto, entity);
        entity.setState(Constants.NEW);
        entity.setEdpState(Constants.NEW);
        entity.setCreateBy(uid);
        entity.setCompanyId(cid);
        entity.setStatus(Constants.ENTITY_ACTIVE);
        var x = evaluationDocumentProcessRepository.save(entity);
        EvaluationDocumentProcess ncr = (EvaluationDocumentProcess) workflowService.startRequest(entity, cid, uid, EvaluationDocumentProcess.class.getSimpleName(), "evaluation_document", entity.getBiddingCode(), "vi");

        return null;
    }

    public EvaluationDocumentProcess getByEvaluation(Long cid, String evaluationId, String evaluationType){
        return evaluationDocumentProcessRepository.findByCompanyIdAndEvaluationIdAndEvaluationType(cid, evaluationId,evaluationType).orElseThrow(() -> new ResourceNotFoundException("EvaluationDocumentProcess not found"));
    }

    public void syncWaiting( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.PENDING , req); // 2 chờ phê duyệt
    }

    public void syncReject( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.REJECT, req); // từ chối
    }

    public void syncApprove( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.APPROVED , req); // 3 phê duyệt
    }

    public void syncCancel( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , Constants.CANCELED_EOFFICE , req); // 3 phê duyệt
    }

    public void syncStage(Long cid , String uid , String stage , Map<String , Object> req) {
        if(req.get("processInstanceId") == null){
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = evaluationDocumentProcessRepository.findByCompanyIdAndStatusAndProcessInstanceId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new EvaluationDocumentProcess());
        if(pr.isNew()){
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setEdpState(stage);
        evaluationDocumentProcessRepository.save(pr);
    }

    public void checkLogError(String data , String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }
}
