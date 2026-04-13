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
public class PurchaseRequisitionItemDto {
    private String id;
    private String purchaseRequisitionId;
    private Long companyId;
    private String prNumber;
    private String materialCode;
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
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
    private String requesterUid;
    private Long refId;
//    private Integer usedQuantity;
}
