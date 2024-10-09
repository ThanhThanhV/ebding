package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class VspPartQuotationDto {
    private String id;
    private String partCode;
    private String vendorSelectionPlanId;
    private BigDecimal generalNetPrice; // tổng giá của item = tổng của (đơn giá * số lượng)
    private BigDecimal generalTaxAmount; // tổng số tiền thuế = tổng của (giá trước thuế * thuế) /100
    private BigDecimal generalTotalAmount; // tổng tiền = tổng giá trước thuế + tổng tiền thuế
    private BigDecimal generalPreAmount; // tổng giá trước thuế = tổng của ( đơn giá * số lượng - giảm giá)
    private BigDecimal packCost; // chi phí đóng gói
    private BigDecimal otherCost;// chi phí khác
    private Boolean reOffer;
    private String needHandle;
    private String vendorCode;
    private List<BidsBaseInfoDto> bidsBaseInfoDtos;
    private String vendorName;
    private String rank;
    private Boolean confirmed;
    private List<BiddingPackageItemQuotationDto> items;
}
