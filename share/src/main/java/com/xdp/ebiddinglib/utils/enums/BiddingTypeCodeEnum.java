package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum BiddingTypeCodeEnum {
    DOMESTIC_OPEN_BIDDING("102"),  // Dau thau rong rai trong nuoc
    INTERNATIONAL_OPEN_BIDDING("101"), // Dau thau rong rai quoc te
    DOMESTIC_LIMITED_BIDDING("104"), // Dau thau hạn che trong nuoc
    INTERNATIONAL_LIMITED_BIDDING("103"),// Dau thau han che quoc te
    APPOINTING_DOMESTIC_CONTRACTOR("115"), // Chi dinh nha thau trong nuoc
    APPOINTING_FOREIGN_CONTRACTOR("110"), // Chỉ dinh nha thau quoc te
    DOMESTIC_NORMAL_COMPETITIVE_OFFER("105"), // Chao hang canh tranh thong thuong trong nuoc
    REGULAR_FOREIGN_COMPETITIVE_OFFER("106"), // Chao hang canh tranh thong thuoc quoc te
    DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER("107"), // Chao hang canh tranh rut gon trong nuoc
    INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER("108"), // Chao hang canh tranh rut gon quoc te
    DIRECT_PURCHASE("100"), // Mua sam truc tiep
    SELF_ACTUALIZATION("self_actualization"), // Tu thuc hien
    DIRECT_NEGOTIATE("111"), // Dam phan truc tiep
    DIRECT_NEGOTIATE_LESS_50("113"), // Dam phan truc tiep duoi 50tr
//    CONTRACT_EXTENSION("contract_extension"),
//    ADDITIONAL_CONTRACT("additional_contract"),
    EXTENSION_AND_ADDITIONAL_CONTRACT("114"), // Gia han bo sung hop dong
    COMPARE_COMPETITIVE_QUOTE("109"), // So sanh bao gia canh tranh
    SIGN_CONTRACT_UNDER_FRAMEWORK_AGREEMENT("112"); // Ky hop dong theo thoa thuan khung

    private final String value;

    BiddingTypeCodeEnum(String value){
        this.value = value;
    }

    public static Stream<BiddingTypeCodeEnum> stream() {
        return Stream.of(BiddingTypeCodeEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(BiddingTypeCodeEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }

    public static String findByAbbr(String abbr){
        for(BiddingTypeCodeEnum v : values()){
            if( v.name().equals(abbr)){
                return v.value;
            }
        }
        return null;
    }
}
