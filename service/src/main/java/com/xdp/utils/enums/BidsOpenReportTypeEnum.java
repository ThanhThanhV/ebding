package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BidsOpenReportTypeEnum {
//    ho so du thau
    BIDS_OPEN_REPORT("BIDS_OPEN_REPORT"),
// ho so de xuat ky thuat
    TECHNICAL_PROPOSAL_REPORT("TECHNICAL_PROPOSAL_REPORT"),
//    ho so de xuat tai chinh
    FINANCIAL_PROPOSAL_REPORT("FINANCIAL_PROPOSAL_REPORT");

    private final String value;
    BidsOpenReportTypeEnum(String value){
        this.value = value;
    }
}
