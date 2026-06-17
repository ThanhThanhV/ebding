package com.xdp.dto;

import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.persistence.Column;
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
public class AppraisalBiddingDocumentDto {
    private String uuid;
    private Long id;
    private String biddingCode;
    private String biddingName;
    private String biddingDocumentId;
    private String biddingDocumentCode;
    private List<String> decisionId;
    private List<String> legalGround; // căn cứ pháp lí
    private String legalGroundOpinion; // ý kiến căn cứ pháp lí
    private List<String> biddingDocumentContent; // nội dung HSMT
    private String biddingDocumentContentOpinion; // ý kiến nội dung HSMT
    private String opinionOther; // các ý kiến khác biệt
    private String opinionOtherContent; // nội dung các ý kiến khác biệt
    private String biddingDocumentContentComment; // nhận xét về nội dung HSMT
    private String accept;
    private String state;
    private List<String> employee;

    private Long processInstanceId;
    private String ppState;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.appraisal_bidding_document.getValue());
        workflowConfig.put("refType", Constants.Entity.appraisal_bidding_document.getValue());
        workflowConfig.put("refId", getId());
    }
}
