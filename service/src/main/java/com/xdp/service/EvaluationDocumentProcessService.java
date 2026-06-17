package com.xdp.service;

import com.xdp.dto.EvaluationDocumentProcessDto;
import com.xdp.ebiddinglib.utils.enums.VendorSelectionMethodEnum;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.BpVendorStateEnum;
import com.xdp.utils.enums.EvaluationEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EvaluationDocumentProcessService {
    private final EvaluationDocumentProcessRepository evaluationDocumentProcessRepository;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final WorkflowService workflowService;
    private final BiddingPackageRepository biddingPackageRepository;
    private final BiddingPackageVendorRepository biddingPackageVendorRepository;

    public EvaluationDocumentProcess create(Long cid, String uid, EvaluationDocumentProcessDto dto) {
        var entity = new EvaluationDocumentProcess();
        MapperUtils.map(dto, entity);
        entity.setState(Constants.NEW);
        entity.setEdpState(Constants.NEW);
        entity.setCreateBy(uid);
        entity.setCompanyId(cid);
        entity.setStatus(Constants.ENTITY_ACTIVE);
        entity = evaluationDocumentProcessRepository.save(entity);

        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                EvaluationDocumentProcess.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(entity).getMap());

        workflowService.startRequest(RequestContext.of(cid, uid), entity.getId(), entityName, entityName, entity.getEvaluationType(), variables);
        return entity;
    }

    public EvaluationDocumentProcessDto getByEvaluation(Long cid, String evaluationId, String evaluationType) {

        EvaluationDocumentProcess process = evaluationDocumentProcessRepository.findByCompanyIdAndEvaluationIdAndEvaluationType(cid, evaluationId, evaluationType).orElseThrow(() -> new ResourceNotFoundException("EvaluationDocumentProcess not found"));
        EvaluationDocumentProcessDto dto = MapperUtils.map(process, EvaluationDocumentProcessDto.class);
        dto.buildConfigWorkflow();
        return dto;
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

    private final EvaluationDocumentRepository evaluationDocumentRepository;
    private final EvaluationFormRepository evaluationFormRepository;
    private final EvaluationCriteriaRepository evaluationCriteriaRepository;

    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        // Kiểm tra sự tồn tại của processInstanceId
        Long processInstanceId = (Long) req.get("processInstanceId");
        if (processInstanceId == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }

        // Lấy yêu cầu hoặc ném ngoại lệ nếu không tìm thấy
        EvaluationDocumentProcess pr = evaluationDocumentProcessRepository
                .findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, processInstanceId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy EvaluationDocumentProcess"));

        // Cập nhật trạng thái
        pr.setEdpState(stage);
        evaluationDocumentProcessRepository.save(pr);

        // Thay đổi hồ sơ nhà thầu nếu trạng thái được phê duyệt
        //cap nhat trang thai GT dua theo phuong thuc sau khi phe duyet Danh gia ky thuat
        if (Constants.APPROVED.equalsIgnoreCase(stage)) {
            BiddingPackage biddingPackage = biddingPackageRepository
                    .findByCode(pr.getBiddingCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói thầu với code = " + pr.getBiddingCode()));
            if (VendorSelectionMethodEnum.VSM_ONE_PHASE_TWO_BRIEFCASE.getValue().equalsIgnoreCase(biddingPackage.getVendorSelectionMethod())) {
                if (pr.getEvaluationType().equalsIgnoreCase(EvaluationEnum.DGKT.getValue())) {
                    biddingPackage.setState(BiddingPackageEnum.REPORT_TECHNICAL_PROPOSAL.getValue());
                }
            } else if (VendorSelectionMethodEnum.VSM_ONE_PHASE_ONE_BRIEFCASE.getValue().equalsIgnoreCase(biddingPackage.getVendorSelectionMethod())) {
                biddingPackage.setState(BiddingPackageEnum.REVIEW_BIDS.getValue());
            }
            List<EvaluationDocumentProcess> allProcesses = evaluationDocumentProcessRepository.findAllByEvaluationId(pr.getEvaluationId());

            // Kiểm tra tất cả các quá trình có trạng thái APPROVED
            if (allProcesses.stream().allMatch(p -> Constants.APPROVED.equalsIgnoreCase(p.getEdpState()))) {
                updateVendorsState(pr.getBiddingCode());
                updateEvaluationDocuments(pr);
//                updateBiddingPackageState(biddingPackage);
            }
            biddingPackageRepository.save(biddingPackage);
        }
    }

    //cập nhật trạng thái nhà thầu
    private void updateVendorsState(String biddingCode) {
        List<BiddingPackageVendor> vendors = biddingPackageVendorRepository.findAllByBiddingPackageCode(biddingCode);
        vendors.forEach(v -> v.setEvaluationState(BpVendorStateEnum.PASS_TECHNICAL.getValue()));
        biddingPackageVendorRepository.saveAll(vendors);
    }

    //Cập nhật trạng thái EvaluationDocument KT và tạo EvaluationDocument dựa theo bộ tiêu chí đánh giá
    private void updateEvaluationDocuments(EvaluationDocumentProcess pr) {
        // Cập nhật các EvaluationDocument kỹ thuật
        List<EvaluationDocument> evaluationDocumentsKT = evaluationDocumentRepository
                .findByCompanyIdAndBiddingCodeAndType(pr.getCompanyId(), pr.getBiddingCode(), "KT");
        evaluationDocumentsKT.forEach(ed -> {
            ed.setState(Constants.APPROVED);
            evaluationDocumentRepository.save(ed);
        });

        // Lấy bộ tiêu chí đánh giá
//        EvaluationForm evaluationForm = evaluationFormRepository
//                .findByCompanyIdAndBiddingCode(pr.getCompanyId(), pr.getBiddingCode())
//                .stream()
//                .findFirst()
//                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mẫu đánh giá"));
//
//        List<EvaluationCriteria> listEvaluationCriteria = evaluationCriteriaRepository
//                .findByCompanyIdAndEvaluationId(pr.getCompanyId(), evaluationForm.getId());
//
//        List<EvaluationDocument> evaluationDocuments = listEvaluationCriteria.stream()
//                .filter(ec -> ec.getShortenCode() != null)
//                .map(ec -> EvaluationDocument.builder()
//                        .companyId(pr.getCompanyId())
//                        .biddingCode(pr.getBiddingCode())
//                        .type("TC")
//                        .evaluationType(ec.getShortenCode())
//                        .evaluationName(ec.getCriteria())
//                        .status(Constants.ENTITY_ACTIVE)
//                        .reOffer("0")
//                        .active(true)
//                        .finalEvaluation(true)
//                        .evaluationDate(Instant.now())
//                        .evaluationId(pr.getEvaluationId())
//                        .evaluationMethod("PASS_OR_FAIL")
//                        .build())
//                .collect(Collectors.toList());
//
//        evaluationDocumentRepository.saveAll(evaluationDocuments);
    }

    private void updateBiddingPackageState(BiddingPackage biddingPackage) {
        biddingPackage.setState(BiddingPackageEnum.REVIEW_BIDS.getValue());
        biddingPackageRepository.save(biddingPackage);
    }


    public void checkLogError(String data, String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }
}
