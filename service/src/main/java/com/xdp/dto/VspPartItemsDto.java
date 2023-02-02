package com.xdp.dto;

import com.xdp.lib.dto.PageResponse;
import com.xdp.model.BiddingPackageItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class VspPartItemsDto {
    private String id;
    private String partCode;
    private String vendorSelectionPlanId;
    private BigDecimal generalNetPrice;
    private BigDecimal generalTaxAmount;
    private BigDecimal generalTotalAmount;
    private PageResponse<BiddingPackageItem> items;
}
