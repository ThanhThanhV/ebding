package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementPlanFilter {
    private Integer status = null;
    private String departmentId;
    private String fundingSourceId;
    private Date year = null;



}
