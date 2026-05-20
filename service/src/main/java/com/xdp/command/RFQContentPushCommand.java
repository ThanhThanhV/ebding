package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class RFQContentPushCommand implements Serializable {
    private String rfqNumber;
    private String rfqType;
    private String prNumber;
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
    private Instant quotationDeadline;
    private String state;
    private String rfqTitle;
    private String divisionRefNo;
    //    cost estimator
    private String estimator;
    private Instant publishDate;
    private String currencyCode;
    private BigDecimal netTotalCost;
    private BigDecimal otherCost;
    private BigDecimal totalAmount;
    private String totalAmountInWord;
    private String name2;
    private String name3;
    private String name4;
}
