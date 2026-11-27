package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class NegoPartItemDto {
    private String materialCode;
    private String materialName;
    private String prNumber;
    private String specifications;
    private String partNo;
    private String manufacturer;
    private String equivalentManufacturer;
    private Integer quantity;
    private Integer maxQuantity;
    private String unit;
    private Long valuationPrice;
    private String currencyCode;
    private Long netPrice;
    private Long taxAmount;
    private Long totalAmount;
    private String purpose;
    private String remark;
    private String biddingPackageCode;
    private String itemNumber;
    private String divisionRefNo;
    private String partCode;
    private String vendorSelectionPlanId;
    private String prItemId;
    private Long pricePerUnit;
    private Integer status;
    private Integer version;
    private String state;
    private Long newPricePerItem;
    private Long priceQuotation;
    private Long preAmount;
    private Long salePrice;
    private Long tax;
    private Long NegoPartId;
    /** Tên xuất xứ (danh mục goods-origin MD mới hoặc chữ nhà thầu nhập ở HSDT). Dữ liệu cũ lưu id danh mục
     *  ebidding-md /origin — POST /item-catalog/migrate đổi sang tên. */
    private String origin;
}
