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
public class CostEstimatingDetailDto {
    private Long id;
    private Long companyId;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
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
