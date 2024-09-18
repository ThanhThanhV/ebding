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
public class ProcurementPlanFilter {
    private String query;
    private List<Integer> status;
    private List<String> departmentId;
    private List<String> fundingSourceId;
    private Date year;



}
