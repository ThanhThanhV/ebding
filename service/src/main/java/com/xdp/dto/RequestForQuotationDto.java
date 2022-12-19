package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class RequestForQuotationDto {
    private String id;
    private String rfqNumber;
    private String rfqType;
    private PurchaseRequisitionDto purchaseRequisition;
    private String vendor;
    private String vendorShortName;
    private String vendorFullName;
    private String email;
    private String phoneNumber;
    private String city;
    private String street;
    private String taxIdentificationNumber;
    private String internationalCallingCode;
    private Date quotationDeadline;
    private String rfqTitle;
    private String divisionRefNo;
    private String estimator;
    private String state;
    private Date publishDate;
    private String currencyCode;
    private BigDecimal netTotalCost;
    private BigDecimal otherCost;
    private BigDecimal totalAmount;
    private String totalAmountInWord;
    private Integer vatPercent;
    private BigDecimal vatAmount;
    private String otherCostRemark;
    private String reply;
    private String vendorState;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
}
