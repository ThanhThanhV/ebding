package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.model.BiddingPackageLetterDecision;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.temporal.ChronoUnit;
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
public class BiddingPackageLetterDto {
    private String uuid;
    private Long id;
    private String code;
    private String description;
    private String biddingPackageCode;
    private String biddingPackageName;
    private Instant closedBiddingDate;
    private Instant newCloseBiddingDate;
    private Instant openedBiddingDate;
    private Instant newOpenedBiddingDate;
    private Long extensionDay;
    private String bidCoverValue;
    private String recipient;
    private Long effectiveBiddingDocumentTime;
    private String effectiveBiddingDocumentUnit;
    private Long newEffectiveBiddingDocumentTime;
    private String newEffectiveBiddingDocumentUnit;
    private Long bidEffectiveCoverTime;
    private String bidEffectiveCoverUnit;
    private Long newBidEffectiveCoverTime;
    private String newBidEffectiveCoverUnit;
    private String currencyCode;
    private String buyerUnit;
    private String remark;
    private String type;
    private String state;
    private Integer status;
    private String deliveryRequirement;
    private String addressRequirement;
    private String deadlinePaymentRequirement;
    private String rfqRemark;
    private Instant deadlineRfqReply;
    private Integer effectiveRfqTime;
    private Instant passwordSupplyTime;
    private String contractType;
    private String receiveLocation;
    private String contact;
    //    thoi diem dang tin len Portal
    private Instant portalOnPublishDate;
    private String extensionReason;
    private Long extensionNumber;
    //    noi dung bao cao
    private String report;
    //    hinh thuc lua chon nha thau
    private String biddingType;
    private String divisionRefNos;
    private String noteLeader;
    private String noteDeputyManager;
    private String authorLevel;
    private List<BiddingPackageVendor> biddingPackageVendors;
    private List<BiddingPackageLetterDecision> decisions;
    private Instant biddingDocumentPublish;
    //    danh sach don hang
    private String prNumbers;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    private String noteBaseAndAdditional;
    private String reportNumber; // số báo cáo/biên bản
    private String vendorDtos; // số báo cáo/biên bản

    private String bplState;

    private Long processInstanceId;


    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.bidding_package_letter.getValue());
        workflowConfig.put("refType", Constants.Entity.bidding_package_letter.getValue());
        workflowConfig.put("refId", getId());
    }
    public Long getExtensionDay(){
        try{
            if(this.newCloseBiddingDate != null && this.closedBiddingDate != null){
                return ChronoUnit.DAYS.between(this.closedBiddingDate, this.newCloseBiddingDate);
            }
        }catch(Exception exception){
           return null;
        }
        return null;
    }

    public List<VendorDto> getVendorDtos() {
        try {
            if (this.vendorDtos == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.vendorDtos, VendorDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
