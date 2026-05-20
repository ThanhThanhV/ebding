package com.xdp.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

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
    @Override
    public int compareTo(PolicyAndDeployDto o) {
        return o.getCreateDate().compareTo(getCreateDate());
    }
}
