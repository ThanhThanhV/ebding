package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.model.BiddingPackageLetterDecision;
import com.xdp.model.BiddingPackageVendor;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingPackageLetterDto {
    private String uuid;
    private Long id;
    private String code;
    private String description;
    private String biddingPackageCode;
    private String biddingPackageName;
    private Date closedBiddingDate;
    private Date newCloseBiddingDate;
    private Date openedBiddingDate;
    private Date newOpenedBiddingDate;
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
    private Date deadlineRfqReply;
    private Integer effectiveRfqTime;
    private Date passwordSupplyTime;
    private String contractType;
    private String receiveLocation;
    private String contact;
    //    thoi diem dang tin len Portal
    private Date portalOnPublishDate;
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
    private Date biddingDocumentPublish;
    //    danh sach don hang
    private String prNumbers;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
    private String noteBaseAndAdditional;
    private String reportNumber; // số báo cáo/biên bản
    private String vendorDtos; // số báo cáo/biên bản

    private String bplState;

    private Long processInstanceId;
    public Long getExtensionDay(){
        try{
            if(this.newCloseBiddingDate != null && this.closedBiddingDate != null){
                return ChronoUnit.DAYS.between(this.closedBiddingDate.toInstant(), this.newCloseBiddingDate.toInstant());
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
