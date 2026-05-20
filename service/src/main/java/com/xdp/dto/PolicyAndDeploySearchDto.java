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
public class PolicyAndDeploySearchDto {
    private List<String> padState;
    private List<String> procurementRequestCode;
    private List<String> createBy;
    private String from;
    private String to;
    private String search;
}
