package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingEvaluationDto {
    private Long id;
    private Long companyId;
    private Instant createDate;
    private String createBy;
    private Instant modifiedDate;
    private String updateBy;
    private Integer status;
    private String biddingPackageCode;
    private String code;
    private String name;
    private String vendorCode;
    private Instant submitDate;
    private String state;
    private Long processInstanceId;
    private String beState;

    List<BiddingEvaluationItemDto> items;
    List<BiddingEvaluationCriteriaDto> technicalCriterias;
    List<BiddingEvaluationCriteriaDto> financicalCriterias;
    VendorDto vendor;
}
