package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class AdjustInvitationDocumentDto {
    private String uuid;
    private Long id;
    private String title;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String vendorSelectionMethod;
    private String biddingType;
    private String additionalBaseOn;
    private String state;
    private String letters; // công văn
    private List<AdjustInvitationDocumentItemDto> items;

    private String aidState;
    private Long processInstanceId;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.adjust_invitation_document.getValue());
        workflowConfig.put("refType", Constants.Entity.adjust_invitation_document.getValue());
        workflowConfig.put("refId", getId());
    }

    public List<DecideDto> getLetters() {
        try {
            if (this.letters == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.letters, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
