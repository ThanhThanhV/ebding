package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.command.BidsOpenReportCreateUpdateCommand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BidsOpenReportDto {
    private String uuid;
    private Long id;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String biddingType;
    private String openAddress;
    private String openMethod;
    private Date closeTime;
    private Date openTime;
    private Date receiveTime;
    private Date openCompleteTime;
    private String type;
    private String state;
    private String currencyCode;
    private String decisionRefNo;
    private Date approvedDate;
    private String authorizationLevel;
    private List<BidsVendorDto> bidsVendors;
    private List<BidsBaseInfoDto> bidsBaseInfos;
    private String reOfferVendors;
    private String officeRepresentatives;
    private String vendorSubmissions;
    private String reOffer;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
    private String reportNumber;
    private String borState;
    private Long processInstanceId;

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
