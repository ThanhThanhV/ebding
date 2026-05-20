package com.xdp.dto;

import com.xdp.command.EvaluationTypeCreateCommand;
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
public class EvaluationTypeCreateUpdateDto {
    private boolean isForBidding;
    private boolean isChange;
    private String actorId;
    private String evaluationTypeId;
    private String evaluationId;
    private Boolean splitPart;
    private List<EvaluationTypeCreateCommand.EvaluationCriteriaCreateCommand> createCommands;
}
