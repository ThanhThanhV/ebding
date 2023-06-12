package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class VspDecisionDto {
    private String id;
    private String number;
    private String effectDate;
    private String releaseDate;
    private String description;
    private String releaseOffice;
    private String vendorSelectionPlanId;
    private String decision;
    private Integer status;
    private String type;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
}
