package com.xdp.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
public class PolicyAndDeployDto implements Comparable<PolicyAndDeployDto>{
    private String uuid;
    private Long id;
    private String version;
    private String biddingId; // mã gói thầu
    private List<String> decisionId; // mã quyết định
    private String estimateReason;
    private String base; // căn cứ ...
    private String padState;
    private String cancelReason;
    private List<VendorPolicyAndDeployDto> vendor; // nhà thầu đề xuất
    private List<DeploymentTeamDto> deploymentTeam;
    private String prNumber;
    private Instant createDate;
    private List<JsonNode> nextStates;
    private String description;
    private String type; // điểu chỉnh, bổ sung
    private List<String> typeDecision; // loại quyết định
    private String title;
    private String authority;
    private String costEstimateRefNo;
    private Instant costEstimateSigning;
    private String procurementRequestCode;

    // quy trình
    private Long processInstanceId;
    private String state;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.policy_and_deploy.getValue());
        workflowConfig.put("refType", Constants.Entity.policy_and_deploy.getValue());
        workflowConfig.put("refId", getId());
    }
    @Override
    public int compareTo(PolicyAndDeployDto o) {
        return o.getCreateDate().compareTo(getCreateDate());
    }
}
