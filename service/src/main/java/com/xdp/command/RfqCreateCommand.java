package com.xdp.command;

import com.xdp.model.BiddingPackageItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class RfqCreateCommand implements Serializable {
    @NotNull(message = "rfq_number_not_null")
    private String rfqNumber;
    private String vendor;
    //    BU_SORT1
    private String vendorShortName;
    //    MC_NAME2
    private String vendorFullName;
    private String email;
    private String phoneNumber;
    private String city;
    private String street;
    //    MST
    private String taxIdentificationNumber;
    //    Country for telephone
    private String internationalCallingCode;
    private Date quotationDeadline;
    private String state;
    private String rfqTitle;
    private String divisionRefNo;
    private Date publishDate;
    //    cost estimator
    private String estimator;
    private String name2;
    private String name3;
    private String name4;

    private String rfqType;
    private String purchaseRequisitionId;
    private String biddingPackageId;
    private String biddingPackageName;
    private String biddingPackageCode;
    private String description;
    private String generalRequirement;
    private BiddingPackageItem biddingPackageItem;
    private String currencyCode;
}
