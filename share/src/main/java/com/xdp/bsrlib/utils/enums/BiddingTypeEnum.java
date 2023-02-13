package com.xdp.bsrlib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum BiddingTypeEnum {
    DOMESTIC_OPEN_BIDDING("domestic_open_bidding"),
    INTERNATIONAL_OPEN_BIDDING("international_open_bidding"),
    DOMESTIC_LIMITED_BIDDING("domestic_limited_bidding"),
    INTERNATIONAL_LIMITED_BIDDING("international_limited_bidding"),
    APPOINTING_DOMESTIC_CONTRACTOR("appointing_domestic_contractor"),
    APPOINTING_FOREIGN_CONTRACTOR("appointing_foreign_contractor"),
    DOMESTIC_NORMAL_COMPETITIVE_OFFER("domestic_normal_competitive_offer"),
    REGULAR_FOREIGN_COMPETITIVE_OFFER("regular_foreign_competitive_offer"),
    DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER("domestic_short_term_competitive_offer"),
    INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER("international_short_term_competitive_offer"),
    DIRECT_PURCHASE("direct_purchase"),
    SELF_ACTUALIZATION("self_actualization"),
    DIRECT_NEGOTIATE("direct_negotiate"),
//    CONTRACT_EXTENSION("contract_extension"),
//    ADDITIONAL_CONTRACT("additional_contract"),
    EXTENSION_AND_ADDITIONAL_CONTRACT("extension_and_additional_contract"),
    COMPARE_COMPETITIVE_QUOTE("compare_competitive_quote"),
    SIGN_CONTRACT_UNDER_FRAMEWORK_AGREEMENT("sign_contract_under_framework_agreement");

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
}
