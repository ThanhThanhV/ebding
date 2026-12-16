package com.xdp.dto;


import com.xdp.utils.JsonUtils;
import com.xdp.command.ProposeContractorCommand;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class DocumentAppraisalReportDto {
    private String uuid;
    private Long id;

    private Long companyId;

    private String type;

    private String state;

    private String biddingPackageCode;

    private String biddingPackageName;

    private String vendorSelectionMethod;

    private String bidSolicitorPropose;

    private String expertTeamPropose;

    private String appraisalTeamPropose;

    private String biddingType;

    private String contractType;

    private String generalDecisionLegalInfo;

    private String baseInfoLegalInfo;

    private String decisionAddGrounds;

    private String baseInfoAddGrounds;

    private String techProEvaluationReport;

    private String financeProposalReport;

    private String vendorSelectionSummary;

    //    ý kiến của tổ thẩm định
    private String appraisalTeamComment;

    //    ve y kien khac biet bao luu
    private String expertDiffOpinionComment;

    private String expertDiffAppraisalComment;

    private String bidDiffOpinionComment;

    private String bidDiffAppraisalComment;

    //    nhận xét
    private String comment;

    private String propose;

    private List<AppraisalContentDto> appraisalContents;

    private String proposeContractor;

    private String appraisalTeamNo;

    private String reportNumber;
    private String note;

    private Instant reportDate;
    // Giá trị trúng thầu: tổng "Giá đã chào bao gồm VAT" các phần trúng thầu (kết quả đàm phán), FE tính khi lưu
    private java.math.BigDecimal winningValue;
    private Long processInstanceId;
    private String darState;

    private String createBy;
    private String updateBy;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.document_appraisal_report.getValue());
        workflowConfig.put("refType", Constants.Entity.document_appraisal_report.getValue());
        workflowConfig.put("refId", getId());
    }

    public DecideDto getAppraisalTeamNo() {
        try {
            if (this.generalDecisionLegalInfo == null) {
                return null;
            }
            return JsonUtils.fromJson(this.appraisalTeamNo, DecideDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<DecideDto> getGeneralDecisionLegalInfo() {
        try {
            if (this.generalDecisionLegalInfo == null) {
                return null;
            }
            return JsonUtils.fromJsonArray(this.generalDecisionLegalInfo, DecideDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<DecideDto> getBaseInfoLegalInfo() {
        try {
            if (this.generalDecisionLegalInfo == null) {
                return null;
            }
            return JsonUtils.fromJsonArray(this.baseInfoLegalInfo, DecideDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<AcProposeDto> getBidSolicitorPropose() {
        try {
            if (this.bidSolicitorPropose == null) {
                return null;
            }
            return JsonUtils.fromJsonArray(this.bidSolicitorPropose, AcProposeDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<AcProposeDto> getExpertTeamPropose() {
        try {
            if (this.expertTeamPropose == null) {
                return null;
            }
            return JsonUtils.fromJsonArray(this.expertTeamPropose, AcProposeDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public DecideDto getTechProEvaluationReport() {
        try {
            if (this.techProEvaluationReport == null) {
                return null;
            }
            return JsonUtils.fromJson(this.techProEvaluationReport, DecideDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public DecideDto getFinanceProposalReport() {
        try {
            if (this.financeProposalReport == null) {
                return null;
            }
            return JsonUtils.fromJson(this.financeProposalReport, DecideDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<ProposeContractorCommand> getProposeContractor() {
        try {
            if (this.proposeContractor == null) {
                return null;
            }
            return JsonUtils.fromJsonArray(this.proposeContractor, ProposeContractorCommand.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
