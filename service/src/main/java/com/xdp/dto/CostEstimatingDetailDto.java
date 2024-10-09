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
public class CostEstimatingDetailDto {
    private Long id;
    private Long companyId;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Integer status;
    private Long costEstimatingId;
    private String prItemId;
    private Long itemId;
    private String currencyCode;
    private String specification;
    private Long unitId;
    private Double quantity;
    private BigDecimal minPrice;
    private BigDecimal estimatedPrice;
    private Double tax;

    private BiddingPackageItemDto prItem;
}
