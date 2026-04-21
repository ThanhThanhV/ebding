package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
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
    private Date effectiveDate;
    private Date expiredDate;
    private String state;
    private Long processInstanceId;

    private Long companyId;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Integer status;

    private List<CompetitiveQuotationItemDto> items;
}
