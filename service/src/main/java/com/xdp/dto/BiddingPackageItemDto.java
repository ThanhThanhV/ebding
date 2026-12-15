package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingPackageItemDto {
    private String id;
    private String materialCode;
    private Long shoppingSectorId; // Lĩnh vực mua sắm theo mã hàng (đã lưu trên dòng, theo giá trị FE truyền)
    private String materialName;
    private String prNumber;
    private String specifications;
    private String partNo;
    private String manufacturer;
    private String equivalentManufacturer;
    private BigDecimal quantity;
    private BigDecimal maxQuantity;
    private String unit;
    private BigDecimal valuationPrice;
    private String currencyCode;
    private BigDecimal netPrice;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private String purpose;
    private String remark;
    private String biddingPackageCode;
    private String itemNumber;
    private String divisionRefNo;
    private String partCode;
    private String vendorSelectionPlanId;
    private String prItemId;
    private BigDecimal pricePerUnit;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    private String state;
    private String requesterUid;
    private Long refId;
}
