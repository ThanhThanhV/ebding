package com.xdp.command;

import com.xdp.dto.DeploymentTeamDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class DeploymentTeamCreateCommand implements Serializable {
    private String prNumber;
    private BigDecimal price;
    private List<String> decisionId; // mã quyết định
    private String estimateReason;
    private String base; // căn cứ ...
    private String deploymentTeamId;
    private List<DeploymentTeamDto> deploymentTeam;
    private String title;
    private String costEstimateRefNo;
    private Instant costEstimateSigning;
}
