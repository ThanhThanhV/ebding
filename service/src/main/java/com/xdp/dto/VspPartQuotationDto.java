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
    private BigDecimal generalNetPrice;
    private BigDecimal generalTaxAmount;
    private BigDecimal generalTotalAmount;
    private BigDecimal packCost;
    private BigDecimal otherCost;
    private Boolean reOffer;
    private String needHandle;
//    ma nha thau duoc de xuat kien nghi trung thau
    private String approvalVendorCode;
    private String approvalVendorName;
//    ma nha thau de xu ly phan bao cao ket qua dam phan
    private String underReviewVendorCode;
    private String underReviewVendorName;
    private List<BiddingPackageItemQuotationDto> items;
}
