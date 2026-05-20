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
public class EaDecisionDto {
    private String id;
    private String number;
    private Instant effectDate;
    private Instant releaseDate;
    private String description;
    private String releaseOffice;
    private String estimateAppraisalId;
    private String decisionId;
}
