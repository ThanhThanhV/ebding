package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;

@Getter
public enum BiddingTypeEnum {
    DOMESTIC_OPEN_BIDDING("domestic_open_bidding"),  // Dau thau rong rai x
//    INTERNATIONAL_OPEN_BIDDING("international_open_bidding"), // Dau thau rong rai quoc te
//    DOMESTIC_LIMITED_BIDDING("domestic_limited_bidding"), // Dau thau hạn che trong nuoc
//    INTERNATIONAL_LIMITED_BIDDING("international_limited_bidding"),// Dau thau han che quoc te
    APPOINTING_DOMESTIC_CONTRACTOR("appointing_domestic_contractor"), // Chi dinh nha thau thong thuong x
//    APPOINTING_FOREIGN_CONTRACTOR("appointing_foreign_contractor"), // Chỉ dinh nha thau quoc te
//    DOMESTIC_NORMAL_COMPETITIVE_OFFER("domestic_normal_competitive_offer"), // Chao hang canh tranh thong thuong trong nuoc
//    REGULAR_FOREIGN_COMPETITIVE_OFFER("regular_foreign_competitive_offer"), // Chao hang canh tranh thong thuoc quoc te
    DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER("domestic_short_term_competitive_offer"), // Chao hang canh tranh rut gon trong nuoc x
//    INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER("international_short_term_competitive_offer"), // Chao hang canh tranh rut gon quoc te
//    DIRECT_PURCHASE("direct_purchase"), // Mua sam truc tiep
//    SELF_ACTUALIZATION("self_actualization"), // Tu thuc hien
//    DIRECT_NEGOTIATE("direct_negotiate"), // Dam phan truc tiep
//    DIRECT_NEGOTIATE_LESS_50("direct_negotiate_less_50"), // Dam phan truc tiep duoi 50tr
//    EXTENSION_AND_ADDITIONAL_CONTRACT("extension_and_additional_contract"), // Gia han bo sung hop dong
//    COMPARE_COMPETITIVE_QUOTE("compare_competitive_quote"), // So sanh bao gia canh tranh
//    SIGN_CONTRACT_UNDER_FRAMEWORK_AGREEMENT("sign_contract_under_framework_agreement"), // Ky hop dong theo thoa thuan khung
//    COMPARE_COMPETITIVE_QUOTE_MACHINE("compare_competitive_quote_machine"), // So sanh bao gia canh tranh - nhà máy
//    PURCHASE_ORDER("purchase_order"),
    PRIVATE_QUOTATION("private_quotation"),
    SHORT_TENDER("short_tender"),//chi dinh nha thau rut gon
    BIDDING("bidding"),//chi dinh nha thau
    COMPETITIVE_OFFER("competitive_offer"); // Chao hang canh tranh
    private final String value;

    BiddingTypeEnum(String value){
        this.value = value;
    }

    public static Stream<BiddingTypeEnum> stream() {
        return Stream.of(BiddingTypeEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(BiddingTypeEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }

    public static List<String> negoOrPurchaseDirect() {
//        return List.of(DIRECT_PURCHASE.name(), DIRECT_NEGOTIATE.name(), COMPARE_COMPETITIVE_QUOTE.name(), EXTENSION_AND_ADDITIONAL_CONTRACT.name());
    return null;
    }
}
