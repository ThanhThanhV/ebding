package com.xdp.dto;

import com.xdp.model.BiddingPackageLetter;
import com.xdp.model.BoRequestReportDecision;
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
public class BoRequestReportDto {
    private String id;
    @Column(columnDefinition = "nvarchar(255)")
    private String biddingPackageCode;
    @Column(columnDefinition = "nvarchar(500)")
    private String biddingPackageName;
    private Instant closeTime;
    private Instant openTime;
    private Instant newCloseTime;
    private Instant newOpenTime;
    private String biddingType;
    private Long extensionNumber;
    private String divisionRefNos;
    private String state;
    private String prNumbers;
    private Instant portalOnPublishDate;
    private Instant biddingDocumentPublish;
    private String description;
    private String reason;
    private String expertTeamId;
    private String expertTeamApprovedRefNo;
    private String noteLeader;
    private String noteDeputyManager;
    private String authorLevel;
    private String noteBaseAndAdditional;
    private List<BoRequestReportVendorDto> vendors;
    private List<BoRequestReportDecision> decisions;
    private List<BiddingPackageLetter> extensionLetters;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    private String reportNumber;
    private Long processInstanceId;
    private String borrState;


    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.bid_open_request_report.getValue());
        workflowConfig.put("refType", Constants.Entity.bid_open_request_report.getValue());
        workflowConfig.put("refId", getId());
    }
}
