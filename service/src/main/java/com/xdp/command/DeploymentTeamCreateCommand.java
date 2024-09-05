package com.xdp.command;

import com.xdp.dto.DeploymentTeamDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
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
    private Date costEstimateSigning;
}
