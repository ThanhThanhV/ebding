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
public class CostEstimatingDto {
    private Long id;
    private Long companyId;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Integer status;
    private String code;
    private String name;
    private String biddingPackageId;
    private String biddingPackageName;
    private String biddingPackageCode;
    private Instant estimateDate;
    private String estimateUserId;
    private Long orgEstimateUserId;
    private String description;
    private String state;
    private String ceState;
    private Long processInstanceId;
    private BigDecimal totalEstimatedPrice;

    private List<CostEstimatingDetailDto> details;

    //for event listener
    private Integer type;
    private String actor;
    private String bpId;

}
