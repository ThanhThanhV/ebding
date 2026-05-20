package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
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
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
}
