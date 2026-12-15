package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PurchaseRequisitionItemDto {
    private String id;
    private String purchaseRequisitionId;
    private Long companyId;
    private String prNumber;
    private String materialCode;
    private Long shoppingSectorId; // Lĩnh vực mua sắm theo mã hàng (đã lưu trên dòng, theo giá trị FE truyền)
    private String materialName;
    private String materialId;
    private String partNumber;
    private String manufacturer;
    private String specifications;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal valuationPrice;
    private String currencyCode;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private String equivalentManufacturer;
    private String purpose;
    private String remark;
    private BigDecimal pricePerUnit;
    private BigDecimal preTaxAmount;
    private Integer perUnit;
    private String itemNumber;
    private String divisionRefNo;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    private String requesterUid;
    private Long refId;
//    private Integer usedQuantity;
}
