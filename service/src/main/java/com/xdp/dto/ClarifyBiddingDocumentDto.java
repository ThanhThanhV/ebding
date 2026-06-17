package com.xdp.dto;

import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class ClarifyBiddingDocumentDto implements Serializable {
    private String id;
    private String type; //2 loại làm rõ HSMT/HSDT
    private String biddingCode;
    private String biddingName;
    private String vendorId;
    private Instant bidSubmissionDate; // thời gian nộp thầu
    private String requiredLocationDocument; // vị trí yêu cầu trong hồ sơ
    private String question; // nội dung cần làm rõ
    private String answer; // phản hồi từ chủ đầu tư
    private String note; // ghi chú
    private String number;
    private List<String> sameQuestion; // trùng lặp
    private List<String> tag; // ghi chú
    private String state;
    private Instant responseDate;
    private String letterCode;
    private Instant signDate;
    private Instant sendQuestionTime;
    private Boolean expired;
    private String contentProfile;
    private String contentEvaluate;
    private String cbdState; // trạng thái quy trình
    private Long processInstanceId; // id quy trình

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.clarify_bidding_document.getValue());
        workflowConfig.put("refType", Constants.Entity.clarify_bidding_document.getValue());
        workflowConfig.put("refId", getId());
    }
 }
