package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PRItemCreateCommand implements Serializable {
    private String materialCode;
    /** Lĩnh vực mua sắm FE truyền theo dòng hàng (lưu nguyên, BE không tra MD). */
    private Long shoppingSectorId;
    private String materialName;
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
    private BigDecimal perUnit; // số lượng
    @NotNull(message = "item_number_not_null")
    private String itemNumber;
    private String status;
    private String biddingPackageId;
}
