package com.xdp.dto;

import com.xdp.lib.dto.PageResponse;
import com.xdp.model.BiddingPackageItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class VspPartItemsDto {
    private String id;
    private String partCode;
    private String vendorSelectionPlanId;
    private BigDecimal generalNetPrice;
    private BigDecimal generalTaxAmount;
    private BigDecimal generalTotalAmount;
    private PageResponse<BiddingPackageItem> items;
}
