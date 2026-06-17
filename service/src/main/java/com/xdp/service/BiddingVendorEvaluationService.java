package com.xdp.service;

import com.xdp.command.SaveVendorEvaluationCommand;
import com.xdp.command.UpdateVendorCriteriaCommand;
import com.xdp.dto.BiddingEvaluationResultSummaryDto;
import com.xdp.lib.dto.RequestContext;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingEvaluationResultSummary;
import com.xdp.model.BiddingVendorEvaluation;
import com.xdp.repository.BiddingEvaluationResultSummaryRepo;
import com.xdp.repository.BiddingVendorEvaluationRepository;
import com.xdp.utils.MapUtils;
import com.xdp.utils.constant.CommonState;
import com.xdp.utils.constant.Constants;
import com.xdp.workflow.sdk.service.WorkflowService;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.xdp.utils.constant.Constants.ACTIVE_STATUS;

@Service
@Slf4j
public class BiddingVendorEvaluationService extends BaseService<BiddingVendorEvaluation, Long, BiddingVendorEvaluationRepository> {
    private final WorkflowService workflowService;
    private final BiddingEvaluationResultSummaryRepo resultSummaryRepo;

    public BiddingVendorEvaluationService(BiddingVendorEvaluationRepository repository,
                                          BiddingEvaluationResultSummaryRepo resultSummaryRepo,
                                          WorkflowService workflowService) {
        super(repository);
        this.workflowService = workflowService;
        this.resultSummaryRepo = resultSummaryRepo;
    }

    @Transactional
    public void saveVendorEvaluation(Long cid, String uid, SaveVendorEvaluationCommand command) {
        List<BiddingVendorEvaluation> evaluationsToSave = new ArrayList<>();

        if (resultSummaryRepo.existsByBiddingCode(command.getBiddingCode())) {
            throw new BusinessException("bid-result-summary-exists");
        }

        BiddingEvaluationResultSummary biddingEvaluationResultSummary =
                BiddingEvaluationResultSummary.builder()
                        .evaluationMethod(command.getEvaluationMethod())
                        .biddingCode(command.getBiddingCode())
                        .financialWeight(command.getFinancialWeight())
                        .technicalWeight(command.getTechnicalWeight())
                        .notes(command.getNotes())
                        .companyId(cid)
                        .createBy(uid)
                        .build();
        biddingEvaluationResultSummary = resultSummaryRepo.save(biddingEvaluationResultSummary);
        String entityName = Pattern.compile("(?=\\p{Upper})").splitAsStream(
                BiddingEvaluationResultSummary.class.getSimpleName()).map(String::toLowerCase).collect(Collectors.joining("_"));
        Map<String, Object> variables = MapUtils.processMapperData(JsonObject.mapFrom(biddingEvaluationResultSummary).getMap());
        workflowService.startRequest(RequestContext.of(cid, uid), biddingEvaluationResultSummary.getId(), entityName, entityName, biddingEvaluationResultSummary.getBiddingCode(), variables);


        for (Map.Entry<String, SaveVendorEvaluationCommand.VendorEvaluationData> entry : command.getEvaluationData().entrySet()) {
            String vendorCode = entry.getKey();
            SaveVendorEvaluationCommand.VendorEvaluationData data = entry.getValue();

            BiddingVendorEvaluation evaluation = BiddingVendorEvaluation.builder()
                    .vendorCode(vendorCode)
                    .companyId(cid)
                    .createBy(uid)
                    .updateBy(uid)
                    .status(Constants.ENTITY_ACTIVE)
                    .state("DRAFT")
                    .evaluatedBy(uid)
                    .evaluatedAt(Instant.now())
                    .bidEvaluationResultSummaryId(biddingEvaluationResultSummary.getId())
                    .build();
            log.info("CREATING new evaluation for vendor: {} in company: {}", vendorCode, cid);

            // CẬP NHẬT tất cả các trường dữ liệu
            evaluation.setEligibilityResult(data.getEligibilityResult());
            evaluation.setTechnicalResult(data.getTechnicalResult());
            evaluation.setTotalPrice(data.getTotalPrice());
            evaluation.setTotalScore(data.getTotalScore());
            evaluation.setTotalScoreText(data.getTotalScoreText());
            evaluation.setVendorRanking(data.getVendorRanking());
            evaluationsToSave.add(evaluation);
        }

        // Lưu tất cả (update hoặc insert)
        List<BiddingVendorEvaluation> savedEvaluations = repository.saveAll(evaluationsToSave);
        log.info("Saved/Updated {} vendor evaluations for bidding code {} in company {}",
                savedEvaluations.size(), command.getBiddingCode(), cid);

        // Log chi tiết
        savedEvaluations.forEach(eval -> {
            log.info("Saved evaluation ID: {} for vendor: {}, company: {}, eligibility: {}, technical: {}, price: {}, rank: {}",
                    eval.getId(), eval.getVendorCode(), eval.getCompanyId(), eval.getEligibilityResult(),
                    eval.getTechnicalResult(), eval.getTotalPrice(), eval.getVendorRanking());
        });
    }

    @Transactional
    public void updateVendorCriteria(Long cid, String uid, UpdateVendorCriteriaCommand command) {

        // Tìm BiddingEvaluationResultSummary từ biddingDocumentId
        BiddingEvaluationResultSummary resultSummary = resultSummaryRepo.findByBiddingCode(command.getBiddingCode());
        if (resultSummary == null) {
            throw new BusinessException("bid-result-summary-not-found");
        }

        // Tìm hoặc tạo BiddingVendorEvaluation
        Optional<BiddingVendorEvaluation> existingOpt = repository
                .findByBidEvaluationResultSummaryIdAndVendorCode(
                        resultSummary.getId(),
                        command.getVendorCode());

        BiddingVendorEvaluation evaluation;

        if (existingOpt.isPresent()) {
            // UPDATE bản ghi hiện có
            evaluation = existingOpt.get();
            evaluation.setUpdateBy(uid);
            evaluation.setEvaluatedBy(uid);
            evaluation.setEvaluatedAt(Instant.now());

            log.info("UPDATING existing evaluation ID: {} for vendor: {} criteria: {} in summary: {}",
                    evaluation.getId(), command.getVendorCode(), command.getCriteriaId(), resultSummary.getId());
        } else {
            // CREATE bản ghi mới
            evaluation = BiddingVendorEvaluation.builder()
                    .bidEvaluationResultSummaryId(resultSummary.getId())
                    .vendorCode(command.getVendorCode())
                    .companyId(cid)
                    .createBy(uid)
                    .updateBy(uid)
                    .status(Constants.ENTITY_ACTIVE)
                    .state("DRAFT")
                    .evaluatedBy(uid)
                    .evaluatedAt(Instant.now())
                    .build();

            log.info("CREATING new evaluation for vendor: {} criteria: {} in summary: {}",
                    command.getVendorCode(), command.getCriteriaId(), resultSummary.getId());
        }

        // Cập nhật chỉ trường được chỉ định
        if ("eligibility".equals(command.getCriteriaId())) {
            evaluation.setEligibilityResult(command.getValue());
        } else if ("technical".equals(command.getCriteriaId())) {
            evaluation.setTechnicalResult(command.getValue());
        }

        BiddingVendorEvaluation saved = repository.save(evaluation);
        log.info("Saved evaluation ID: {} for vendor: {}, criteria: {}, value: {}, company: {}",
                saved.getId(), command.getVendorCode(), command.getCriteriaId(), command.getValue(), cid);
    }

    public BiddingEvaluationResultSummaryDto findByBiddingCodeAndStatus(Long cid, String packageCode, Integer status) {
        BiddingEvaluationResultSummary resultSummary = resultSummaryRepo.findByBiddingCode(packageCode);
        if (resultSummary == null) {
            return null;
        }

        BiddingEvaluationResultSummaryDto summaryDto = MapperUtils.map(resultSummary, BiddingEvaluationResultSummaryDto.class);
        List<BiddingVendorEvaluation> evaluations = repository.findByBidEvaluationResultSummaryId(resultSummary.getId());
        summaryDto.setEvaluationsDetails(evaluations);
        summaryDto.buildConfigWorkflow();
        return summaryDto;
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

    @Transactional
    public void syncStage(Long cid, String uid, String stage, Map<String, Object> req) {
        if (req.get("processInstanceId") == null) {
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        BiddingEvaluationResultSummary pr = resultSummaryRepo.findByCompanyIdAndStatusAndId(cid, ACTIVE_STATUS, Long.parseLong(req.get("processInstanceId").toString())).orElse(new BiddingEvaluationResultSummary());
        if (pr.isNew()) {
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setState(stage);
        resultSummaryRepo.save(pr);
    }
}