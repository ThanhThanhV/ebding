package com.xdp.dto;

import com.xdp.command.EaCreateUpdateCommand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EaCreateUpdateDto {
    private String actorId;
    private String estimateAppraisalId;
    private List<EaCreateUpdateCommand.EaDecisionCreateCommand> decisionCreateCommandList;
}
