package com.xdp.dto;

import com.xdp.model.BiddingPackageItem;
import com.xdp.model.RequestForQuotationItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class RequestForQuotationDto {
    private String id;

    private PurchaseRequisitionDto purchaseRequisition;

    private String email;
    private String phoneNumber;
    private String city;
    private String street;
    private String taxIdentificationNumber;
    private String internationalCallingCode;
    private String rfqTitle;
    private String divisionRefNo;
    private String estimator;
    private String state;
    private Instant publishDate;
    private String currencyCode;
    private BigDecimal netTotalCost;
    private BigDecimal otherCost;
    private BigDecimal totalAmount;
    private String totalAmountInWord;
    private Integer vatPercent;
    private BigDecimal vatAmount;
    private String otherCostRemark;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    private String evaluationResult;

    private String purchaseRequisitionId;
    private String biddingPackageId;
    private String biddingPackageName;
    private String rfqNumber;
    private String vendor;
    private String vendorShortName;
    private String vendorFullName;
    private Instant quotationDeadline;
    private String rfqType;
    private String description;
    private String generalRequirement;
//    private BiddingPackageItem biddingPackageItem;
    private List<RequestForQuotationItem> requestForQuotationItemList;

}
