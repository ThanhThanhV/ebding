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
public class HandleSituationDetailDto {
    private String id;
    private String handleSituationLetterId;
    private String categoryCode;
    private String partCode;
    private String evaluationResult;
    private String handleSituationMethod;
    private String report;
    private String propose;
    private Date negotiationTime;
    private String negotiationContent;
    private String remark;
    private Date reOfferExpirationTime;
    private String reOfferPlan;
}
