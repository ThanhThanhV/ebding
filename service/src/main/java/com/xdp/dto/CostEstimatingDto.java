package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class CostEstimatingDto {
    private Long id;
    private Long companyId;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Integer status;
    private String code;
    private String name;
    private String biddingPackageId;
    private String biddingPackageName;
    private String biddingPackageCode;
    private Date estimateDate;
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
