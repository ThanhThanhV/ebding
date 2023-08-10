package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingPackageItemQuotationDto {
    private String materialCode;
    private String id;
    private String materialName;
    private String prNumber;
    private String specifications;
    private String partNo;
    private String manufacturer;
    private String equivalentManufacturer;
    private BigDecimal quantity;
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
    private String partCode; //phần
    private String vendorSelectionPlanId; // id kế hoạch lựa chọn nhà thầu
    private String prItemId;
    private BigDecimal pricePerUnit;
    private BigDecimal priceQuotation; //báo giá (màn phía portal)
    private BigDecimal newPriceQuotation;
    private BigDecimal tax; //thuế
    private String producer;
    private BigDecimal pricePerItem;
    private String state;
    private String vendorId;
    private BigDecimal newPricePerItem;
    private BigDecimal newPricePerItemPortal; // ~  đơn giá mới (màn phía portal)
    private BigDecimal salePrice; // ~  giá giảm giá (màn phía portal)
    private String note; // Ghi chú
    private String currencyUnit; // Đơn vị tiền tệ
    private BigDecimal packCost;
    private BigDecimal otherCost;
    private BigDecimal preAmount; // thành tiền
    private String reOffer;
    private String vendorName;
    private String type;
    private String itemId;
    private Integer status;
}
