package com.xdp.dto;

import com.xdp.command.EvaluationFormV2Command;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.evaluation_vendor_process.getValue());
        workflowConfig.put("refType", Constants.Entity.evaluation_vendor_process.getValue());
        workflowConfig.put("refId", getId());
    }
}
