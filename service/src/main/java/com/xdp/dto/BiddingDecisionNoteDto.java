package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.utils.StringFormat;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingDecisionNoteDto {
    private String id;
    private String code;
    private String type;
    private String state;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String vendorSelectionMethod;
    private String decisions; // quyết định
    private String propose;
    private String reason;
    private String partNumbers;
    private String evaluationResult;
    private String suggest;
    private String basedOn;
    private String changeContent;
    private String sentEmailVendors;

    private String bdnState;
    private Long processInstanceId;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.appraisal_bidding_document.getValue());
        workflowConfig.put("refType", Constants.Entity.aprraisal_vendor_selection_plan.getValue());
        workflowConfig.put("refId", getId());
    }

    public List<DecideDto> getDecisions() {
        try {
            if (this.decisions == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.decisions, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<ChangeContentDto> getChangeContent() {
        try {
            if (this.changeContent == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.changeContent, ChangeContentDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<String> getPartNumbers() {
        try {
            if (this.partNumbers == null) {
                return null;
            }
            // split có thể có nhiều --> ;ALL;1;2;3; --> remove first and last character of string
            return StringFormat.parsToList(this.partNumbers, ";");
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<String> getSentEmailVendors() {
        try {
            if (this.sentEmailVendors == null) {
                return new ArrayList<>();
            }
            return StringFormat.parsToList(this.sentEmailVendors, ";");
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return new ArrayList<>();
        }
    }

}
