package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BpEvaluationCancelDto {
    private String actorId;
    private String biddingPackageCode;
    private String task;
    private String vendorSelectionMethod;
    private String bpState;
}
