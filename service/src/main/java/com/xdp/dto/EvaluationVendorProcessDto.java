package com.xdp.dto;

import com.xdp.command.EvaluationFormV2Command;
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
public class EvaluationVendorProcessDto {
    private Long id;
    private String name;
    private String code;
    private Short evaluationType;
    private String vendorId;
    private Long projectId;
    private String period;
    private String state;
    Long processInstanceId;
    private String type;
    private Integer status;
    private Long reviewGroupId;
    private List<EvaluationFormV2Command> evaluationForm;
}
