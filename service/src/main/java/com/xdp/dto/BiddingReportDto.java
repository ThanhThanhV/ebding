package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.command.BiddingReportNegotiateContractCommand;
import com.xdp.command.DecisionCommand;
import com.xdp.utils.ValidList;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.enums.BiddingReportTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingReportDto {
    private String uuid;
    private Long id;
    private String code;
    private String type;
    private String state;
    private String biddingPackageId;
    private String typeReport;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String vendorSelectionMethod;
    private Instant emitDate;
    private String decisions; // quyết định
    private String negotiateContracts; // quyết định
    private String letters; // công văn
    private String propose;
    private String reason;
    private String biddingType;
    private String contractType;
    private String evaluationResult; // kết quả đánh giá
    private Instant createDate;
    private String evaluationDate;
    private String additionalContent; // lý do
    private String reportNumber;
    private String evaluationMethods;
    private String supplement;
    private String codeTBMT;
    private String brState;
    private Long processInstanceId;
    private String createBy;
    private String updateBy;
    private Integer status;



    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.bidding_report.getValue());
        workflowConfig.put("refType", Constants.Entity.bidding_report.getValue());
        workflowConfig.put("refId", getId());
    }

    public List<DecisionCommand> getDecisions() {
        try {
            if (this.decisions == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.decisions, DecisionCommand[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<DecideDto> getLetters() {
        try {
            if (this.letters == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.letters, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public Object getPropose() {
        try {
            if (this.propose == null) {
                return null;
            }
//            if (Objects.equals(this.type, BiddingReportTypeEnum.EVALUATE_FINANCIAL_REPORT.getValue())){
            if (List.of(BiddingReportTypeEnum.EVALUATE_FINANCIAL_REPORT.getValue(),
                    BiddingReportTypeEnum.EVALUATE_BRIEF_REPORT.getValue(),
                    BiddingReportTypeEnum.EVALUATE_ADJUST_QUOTATION_BRIEF_REPORT.getValue()).contains(this.type)) {
                return Arrays.asList(new Gson().fromJson(this.propose, BiddingReportProposeDto[].class));
            } else {
                return this.propose;
            }
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public Object getNegotiateContracts() {
        try {
            if (this.negotiateContracts == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.negotiateContracts, BiddingReportNegotiateContractCommand[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public Object getEvaluationResult() {
        try {
            if (this.evaluationResult == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.evaluationResult, BiddingReportEvaluationResultDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
