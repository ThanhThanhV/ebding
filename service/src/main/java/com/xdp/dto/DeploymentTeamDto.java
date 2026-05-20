package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class DeploymentTeamDto {
    private String id;
    private String deploymentTeamId;
    private String employeeId;
    private String employeeName;
    private String employeePart;
    private String role;
    @NotBlank
    private Integer time;
    private String description;
    private String gender;
    private String email;
    private String hierarchyArea; // viết tắt đơn vị
    private List<String> prNumber;
    private String state;
    private String note;
    private boolean inPR;
    private String groupTeam;
}
