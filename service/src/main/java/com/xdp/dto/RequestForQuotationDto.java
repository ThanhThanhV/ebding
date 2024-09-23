package com.xdp.dto;

import com.xdp.model.BiddingPackageItem;
import com.xdp.model.RequestForQuotationItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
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
    private Date publishDate;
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
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
    private String evaluationResult;

    private String purchaseRequisitionId;
    private String biddingPackageId;
    private String biddingPackageName;
    private String rfqNumber;
    private String vendor;
    private String vendorShortName;
    private String vendorFullName;
    private Date quotationDeadline;
    private String rfqType;
    private String description;
    private String generalRequirement;
//    private BiddingPackageItem biddingPackageItem;
    private List<RequestForQuotationItem> requestForQuotationItemList;

}
