package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BiddingReportTypeEnum {
    EVALUATE_TECHNICAL_REPORT("EVALUATION_TECHNICAL_REPORT"),
    EVALUATE_FINANCIAL_REPORT("EVALUATE_FINANCIAL_REPORT"),
    EVALUATE_ADJUST_QUOTATION_BRIEF_REPORT("EVALUATE_ADJUST_QUOTATION_BRIEF_REPORT"),
    EVALUATE_BRIEF_REPORT("EVALUATE_BRIEF_REPORT");

    private final String value;
    BiddingReportTypeEnum(String value){
        this.value = value;
    }
}
