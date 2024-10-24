package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum HandleSituationLetterEnum {
    XLTH_SDG("XLTH_SDG"), // Xu ly tinh huong sau danh gia
    TTQD_HT("TTQD_HT"), // TT/QD huy thau
    TTQD_HT_DTL("TTQD_HT_DTL"), //TT/QD huy thau va dau thau lai
    HSMT_HSYC("HSMT_HSYC"); //dieu chinh HSMT/HSYC
    private final String value;
    HandleSituationLetterEnum(String value){
        this.value = value;
    }

}
