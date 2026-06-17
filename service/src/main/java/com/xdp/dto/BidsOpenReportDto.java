package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.command.BidsOpenReportCreateUpdateCommand;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BidsOpenReportDto {
    private String uuid;
    private Long id;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String biddingType;
    private String openAddress;
    private String openMethod;
    private Instant closeTime;
    private Instant openTime;
    private Instant receiveTime;
    private Instant openCompleteTime;
    private String type;
    private String state;
    private String currencyCode;
    private String decisionRefNo;
    private Instant approvedDate;
    private String authorizationLevel;
    private List<BidsVendorDto> bidsVendors;
    private List<BidsBaseInfoDto> bidsBaseInfos;
    private String reOfferVendors;
    private String officeRepresentatives;
    private String vendorSubmissions;
    private String reOffer;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    private String reportNumber;
    private String borState;
    private Long processInstanceId;


    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.bids_open_report.getValue());
        workflowConfig.put("refType", Constants.Entity.bids_open_report.getValue());
        workflowConfig.put("refId", getId());
    }

    public List<BidsOpenReportCreateUpdateCommand.ReOfferVendors> getReOfferVendors() {
        try {
            if (this.reOfferVendors == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.reOfferVendors, BidsOpenReportCreateUpdateCommand.ReOfferVendors[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<BidsOpenReportCreateUpdateCommand.OfficeRepresentative> getOfficeRepresentatives() {
        try {
            if (this.officeRepresentatives == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.officeRepresentatives,
                    BidsOpenReportCreateUpdateCommand.OfficeRepresentative[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<VendorSubmissionDto> getVendorSubmissions(){
        try {
            if (this.vendorSubmissions == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.vendorSubmissions,
                    VendorSubmissionDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
