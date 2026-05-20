package com.xdp.command;

import com.xdp.model.BiddingPackageItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class RfqCreateCommand implements Serializable {
//    private String rfqNumber;
//    private String vendor;
    //    BU_SORT1
    private String vendorShortName;
    //    MC_NAME2
//    private String vendorFullName;
    private String email;
    private String phoneNumber;
    private String city;
    private String street;
    //    MST
    private String taxIdentificationNumber;
    //    Country for telephone
    private String internationalCallingCode;
//    private Instant quotationDeadline;
//    private String state;
    private String rfqTitle;
    private String divisionRefNo;
    private Instant publishDate;
    //    cost estimator
    private String estimator;
    private String name2;
    private String name3;
    private String name4;

    //rfq new
    private String purchaseRequisitionId;
    private String biddingPackageId;
    private String biddingPackageName;
    private String biddingPackageCode;
    @NotNull(message = "rfq_number_not_null")
    private String rfqNumber;
    private String vendor;
    private String vendorFullName;
    private String name;
    private Instant quotationDeadline;
    private String rfqType;
    private String description;
    private String getGeneralRequirement;
    private String currencyCode;
    private String state;
}
