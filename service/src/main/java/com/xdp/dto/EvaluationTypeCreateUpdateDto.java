package com.xdp.dto;

import com.xdp.command.EvaluationTypeCreateCommand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationTypeCreateUpdateDto {
    private boolean isForBidding;
    private boolean isChange;
    private String actorId;
    private String evaluationTypeId;
    private String evaluationId;
    private Boolean splitPart;
    private List<EvaluationTypeCreateCommand.EvaluationCriteriaCreateCommand> createCommands;
}
