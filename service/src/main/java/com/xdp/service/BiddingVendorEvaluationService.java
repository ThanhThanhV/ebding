package com.xdp.service;

import com.xdp.command.SaveVendorEvaluationCommand;
import com.xdp.command.UpdateVendorCriteriaCommand;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.model.BiddingVendorEvaluation;
import com.xdp.repository.BiddingVendorEvaluationRepository;
import com.xdp.utils.constant.Constants;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Log4j2
public class BiddingVendorEvaluationService extends BaseService<BiddingVendorEvaluation, Long, BiddingVendorEvaluationRepository> {

    public BiddingVendorEvaluationService(BiddingVendorEvaluationRepository repository) {
        super(repository);
    }

    @Transactional
    public void saveVendorEvaluation(Long cid, String uid, SaveVendorEvaluationCommand command) {
        List<BiddingVendorEvaluation> evaluationsToSave = new ArrayList<>();

        for (Map.Entry<String, SaveVendorEvaluationCommand.VendorEvaluationData> entry : command.getEvaluationData().entrySet()) {
            String vendorCode = entry.getKey();
            SaveVendorEvaluationCommand.VendorEvaluationData data = entry.getValue();

            // TÌM KIẾM bản ghi hiện có (bao gồm cả companyId)
            Optional<BiddingVendorEvaluation> existingOpt = repository
                    .findByBiddingDocumentIdAndVendorCodeAndCompanyIdAndStatus(
                            command.getBiddingDocumentId(),
                            vendorCode,
                            cid,
                            Constants.ENTITY_ACTIVE);

            BiddingVendorEvaluation evaluation;

            if (existingOpt.isPresent()) {
                // UPDATE bản ghi hiện có
                evaluation = existingOpt.get();
                evaluation.setUpdateBy(uid);
                evaluation.setEvaluatedBy(uid);
                evaluation.setEvaluatedAt(new Date());
                evaluation.setNotes(command.getNotes());

                log.info("UPDATING existing evaluation ID: {} for vendor: {} in company: {}",
                        evaluation.getId(), vendorCode, cid);
            } else {
                // TẠO MỚI bản ghi
                evaluation = BiddingVendorEvaluation.builder()
                        .biddingDocumentId(command.getBiddingDocumentId())
                        .vendorCode(vendorCode)
                        .companyId(cid)
                        .createBy(uid)
                        .updateBy(uid)
                        .status(Constants.ENTITY_ACTIVE)
                        .state("DRAFT")
                        .evaluatedBy(uid)
                        .evaluatedAt(new Date())
                        .notes(command.getNotes())
                        .build();

                log.info("CREATING new evaluation for vendor: {} in company: {}", vendorCode, cid);
            }

            // CẬP NHẬT tất cả các trường dữ liệu
            evaluation.setEligibilityResult(data.getEligibilityResult());
            evaluation.setTechnicalResult(data.getTechnicalResult());
            evaluation.setTotalPrice(data.getTotalPrice());
            evaluation.setTotalScore(data.getTotalScore());
            evaluation.setTotalScoreText(data.getTotalScoreText());
            evaluation.setVendorRanking(data.getVendorRanking());
            evaluation.setEvaluationMethod(command.getEvaluationMethod());
            evaluation.setTechnicalWeight(command.getTechnicalWeight());
            evaluation.setFinancialWeight(command.getFinancialWeight());

            evaluationsToSave.add(evaluation);
        }

        // Lưu tất cả (update hoặc insert)
        List<BiddingVendorEvaluation> savedEvaluations = repository.saveAll(evaluationsToSave);
        log.info("Saved/Updated {} vendor evaluations for bidding document {} in company {}",
                savedEvaluations.size(), command.getBiddingDocumentId(), cid);

        // Log chi tiết
        savedEvaluations.forEach(eval -> {
            log.info("Saved evaluation ID: {} for vendor: {}, company: {}, eligibility: {}, technical: {}, price: {}, rank: {}",
                    eval.getId(), eval.getVendorCode(), eval.getCompanyId(), eval.getEligibilityResult(),
                    eval.getTechnicalResult(), eval.getTotalPrice(), eval.getVendorRanking());
        });
    }

    @Transactional
    public void updateVendorCriteria(Long cid, String uid, UpdateVendorCriteriaCommand command) {

        // Tìm hoặc tạo bản ghi (bao gồm cả companyId)
        Optional<BiddingVendorEvaluation> existingOpt = repository
                .findByBiddingDocumentIdAndVendorCodeAndCompanyIdAndStatus(
                        command.getBiddingDocumentId(),
                        command.getVendorCode(),
                        cid,
                        Constants.ENTITY_ACTIVE);

        BiddingVendorEvaluation evaluation;

        if (existingOpt.isPresent()) {
            // UPDATE bản ghi hiện có
            evaluation = existingOpt.get();
            evaluation.setUpdateBy(uid);
            evaluation.setEvaluatedBy(uid);
            evaluation.setEvaluatedAt(new Date());
            evaluation.setNotes(command.getNotes());

            log.info("UPDATING existing evaluation ID: {} for vendor: {} criteria: {} in company: {}",
                    evaluation.getId(), command.getVendorCode(), command.getCriteriaId(), cid);
        } else {
            // CREATE bản ghi mới
            evaluation = BiddingVendorEvaluation.builder()
                    .biddingDocumentId(command.getBiddingDocumentId())
                    .vendorCode(command.getVendorCode())
                    .companyId(cid)
                    .createBy(uid)
                    .updateBy(uid)
                    .status(Constants.ENTITY_ACTIVE)
                    .state("DRAFT")
                    .evaluatedBy(uid)
                    .evaluatedAt(new Date())
                    .notes(command.getNotes())
                    .build();

            log.info("CREATING new evaluation for vendor: {} criteria: {} in company: {}",
                    command.getVendorCode(), command.getCriteriaId(), cid);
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

    public List<BiddingVendorEvaluation> findByBiddingDocumentIdAndStatus(Long cid, Long biddingDocumentId, Integer status) {
        return repository.findByBiddingDocumentIdAndCompanyIdAndStatus(biddingDocumentId, cid, status);
    }

    public List<String> findDistinctVendorCodesByBiddingDocumentId(Long cid, Long biddingDocumentId, Integer status) {
        return repository.findDistinctVendorCodesByBiddingDocumentIdAndCompanyId(biddingDocumentId, cid, status);
    }

    @Transactional
    public void deleteByBiddingDocumentIdAndStatus(Long cid, Long biddingDocumentId, Integer status) {
        repository.deleteByBiddingDocumentIdAndCompanyIdAndStatus(biddingDocumentId, cid, status);
    }
}