package com.xdp.dto;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class RequestForQuotationItemDto {
    private String id;
    private String prNumber;
    private String rfqNumber;
    private String itemNumber;
    private Integer prItemNumber;
    private String name;
    private String remark;
    private String unit;
    private Integer perUnit;
    private String currencyCode;
    private String oem;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;

    //biddingPackageItem
    private String materialCode;
    private String materialName;
    private String description;
    private String serialNumber;
    private Integer quantity;
    private BigDecimal netPrice;
    private BigDecimal netTotalAmount;
    private BigDecimal taxAmount;
    private String taxPercent;
    private BigDecimal totalAmount;
    private Date plannedDeliveryTime;
    private String note;
    private String specifications;
    private String partNo;
    private String manufacturer;
    private String equivalentManufacturer;
    private BigDecimal valuationPrice;
    private String purpose;
    private String biddingPackageCode;
    private String divisionRefNo;
    private String partCode; //phần
    private String vendorSelectionPlanId; // id kế hoạch lựa chọn nhà thầu
    private String prItemId;
    private BigDecimal pricePerUnit;
    private BigDecimal pricePerUnitNew;
    private String state; // trạng thái, mặc định các trạng thái null: BiddingPackageItemEnum
    private String biddingPackageId;
}
