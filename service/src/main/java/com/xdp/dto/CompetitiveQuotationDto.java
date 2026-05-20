package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CompetitiveQuotationDto {

    private Long id;
    private String quotationCode;
    private String title;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String vendorCode;
    private String vendorName;
    private Integer quoteVersion;
    private String paymentTermCode;
    private String paymentMethodCode;
    private String commercialTermCode;
    private Instant effectiveDate;
    private Instant expiredDate;
    private String state;
    private Long processInstanceId;

    private Long companyId;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Integer status;

    private List<CompetitiveQuotationItemDto> items;
}
