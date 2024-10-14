package com.xdp.service;

import com.xdp.dto.EvaluationDocumentProcessDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.BpVendorStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EvaluationDocumentProcessService {
    private final EvaluationDocumentProcessRepository evaluationDocumentProcessRepository;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final WorkflowService workflowService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageVendorRepository biddingPackageVendorRepository;
    public EvaluationDocumentProcess create(Long cid, String uid, EvaluationDocumentProcessDto dto){
        var entity = new EvaluationDocumentProcess();
         MapperUtils.map(dto, entity);
        entity.setState(Constants.NEW);
        entity.setEdpState(Constants.NEW);
        entity.setCreateBy(uid);
        entity.setCompanyId(cid);
        entity.setStatus(Constants.ENTITY_ACTIVE);
        EvaluationDocumentProcess ncr = (EvaluationDocumentProcess) workflowService.startRequest(entity, cid, uid, EvaluationDocumentProcess.class.getSimpleName(), "evaluation_document", entity.getEvaluationType(), "vi");
        return evaluationDocumentProcessRepository.save(entity);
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

    private final EvaluationDocumentRepository evaluationDocumentRepository;
    private final EvaluationFormRepository evaluationFormRepository;
    private final EvaluationCriteriaRepository evaluationCriteriaRepository;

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

        //thay doi ho so nha thau
        if (Constants.APPROVED.equalsIgnoreCase(stage)) {
            BiddingPackage biddingPackage = biddingPackageRepository.findByCode(pr.getBiddingCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói thầu với code = " + pr.getBiddingCode()));

            List<EvaluationDocumentProcess> allProcesses = evaluationDocumentProcessRepository.findAllByEvaluationId(pr.getEvaluationId());

            if (allProcesses.stream().allMatch(p -> Constants.APPROVED.equalsIgnoreCase(p.getEdpState()))) {
                List<BiddingPackageVendor> vendors = biddingPackageVendorRepository.findAllByBiddingPackageCode(pr.getBiddingCode());

                // Cập nhật trạng thái cho tất cả các vendor
                vendors.forEach(v -> v.setEvaluationState(BpVendorStateEnum.PASS_TECHNICAL.getValue()));
                biddingPackageVendorRepository.saveAll(vendors);

                //Lay bo tieu chi danh gia
                List<EvaluationForm> evaluationFormList = evaluationFormRepository.findByCompanyIdAndBiddingCode(pr.getCompanyId(), pr.getBiddingCode());
                EvaluationForm evaluationForm = evaluationFormList.get(0);

                String evaluationFormId = evaluationForm.getId();

                List<EvaluationCriteria> listEvaluationCriteria = evaluationCriteriaRepository.findByCompanyIdAndEvaluationTypeId(pr.getCompanyId(), evaluationFormId);

                List<EvaluationDocument> evaluationDocuments = new ArrayList<>();
                for(EvaluationCriteria evaluationCriteria : listEvaluationCriteria){
                    evaluationDocuments.add(EvaluationDocument.builder()
                            .companyId(pr.getCompanyId())
                            .biddingCode(pr.getBiddingCode())
                            .type("TC")
                            .evaluationType(evaluationCriteria.getShortenCode())
                            .status(Constants.ENTITY_ACTIVE)
                            .reOffer("0")
                            .active(true)
                            .finalEvaluation(true)
//                            .vendorCode(bpv.getCode())
//                            .vendorName(bpv.getFormalName())
//                            .partCode(bpv.getPartCodes())
                            .evaluationDate(new Date())
                            .evaluationId(pr.getEvaluationId())
                            .evaluationMethod("PASS_OR_FAIL")
                            .build());
                }

                evaluationDocumentRepository.saveAll(evaluationDocuments);

                // Đổi trạng thái gói thầu nếu tất cả đều được approve
                biddingPackage.setState(BiddingPackageEnum.REVIEW_BIDS.getValue());
                biddingPackageRepository.save(biddingPackage);
            }

        }
    }

    public void checkLogError(String data , String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }
}
