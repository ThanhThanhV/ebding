package com.xdp.command;

import com.xdp.dto.DeploymentTeamDto;
import com.xdp.dto.VendorPolicyAndDeployDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PolicyAndDeployCreateCommand implements Serializable {
    private Long id;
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
    private String authority;
    private String procurementRequestCode;
}
