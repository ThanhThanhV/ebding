package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum BidsOpenReportTypeEnum {
//   bien ban tiep nhan va mo  ho so du thau
    BIDS_OPEN_REPORT("BIDS_OPEN_REPORT"),
// bien ban tiep nhan va mo ho so de xuat ky thuat
    TECHNICAL_PROPOSAL_REPORT("TECHNICAL_PROPOSAL_REPORT"),
//    bien ban tiep nhan va mo ho so de xuat tai chinh
    FINANCIAL_PROPOSAL_REPORT("FINANCIAL_PROPOSAL_REPORT"),
//    bien ban mo ho so chao lai gia
    PRICE_RE_OFFER_REPORT("PRICE_RE_OFFER_REPORT");

    private final String value;
    BidsOpenReportTypeEnum(String value){
        this.value = value;
    }
}
