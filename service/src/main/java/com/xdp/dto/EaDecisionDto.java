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
public class EaDecisionDto {
    private String id;
    private String number;
    private Date effectDate;
    private Date releaseDate;
    private String description;
    private String releaseOffice;
    private String estimateAppraisalId;
    private String decisionId;
}
