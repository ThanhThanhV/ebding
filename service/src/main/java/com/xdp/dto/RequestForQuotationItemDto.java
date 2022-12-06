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
public class RequestForQuotationItemDto {
    private String id;
    private String prNumber;
    private String rfqNumber;
    private String itemNumber;
    private Integer prItemNumber;
    private String materialCode;
    private String name;
    private String description;
    private String remark;
    private Date plannedDeliveryTime;
    private Integer quantity;
    private String unit;
    private BigDecimal netPrice;
    private Integer perUnit;
    private String currencyCode;
    private BigDecimal otherCost;
    private BigDecimal netTotalAmount;
    private BigDecimal totalAmount;
    private String totalAmountInWord;
    private String serialNumber;
    private String oem;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
}
