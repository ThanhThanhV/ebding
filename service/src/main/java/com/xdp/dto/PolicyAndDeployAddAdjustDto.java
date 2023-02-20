package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PolicyAndDeployAddAdjustDto implements Serializable {
    private String id;
    private String biddingId; // mã gói thầu
    private List<String> decisionId; // mã quyết định
    private String estimateReason;
    private String base; // căn cứ ...
    private List<String> teams;
    private List<VendorPolicyAndDeployDto> vendor; // nhà thầu đề xuất
    private List<DeploymentTeamDto> deploymentTeam;
    private List<String> prNumber;
    private String description;
    private String title;
    private String type;
}
