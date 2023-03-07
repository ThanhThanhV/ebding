package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BidsOpenReportDto {
    private String id;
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
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
}
