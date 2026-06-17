package com.xdp.command;

import com.xdp.dto.SupplierSelectionResultItemDto;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SupplierSelectResultCommand implements Serializable {
    private Long id;
    @Column(unique = true)
    private String biddingPackageCode;
    private String selectionMethod;
    private String vendorCode;
    private String code;
    private Instant createDate;
    private String state;
    private Long processInstanceId;
    List<SupplierSelectionResultItemDto> items;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.supplier_selection_result.getValue());
        workflowConfig.put("refType", Constants.Entity.supplier_selection_result.getValue());
        workflowConfig.put("refId", getId());
    }
}
