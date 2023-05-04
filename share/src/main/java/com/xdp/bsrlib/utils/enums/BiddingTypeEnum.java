package com.xdp.bsrlib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum BiddingTypeEnum {
    DOMESTIC_OPEN_BIDDING("domestic_open_bidding"),  // Đấu thầu rộng rãi trong nước
    INTERNATIONAL_OPEN_BIDDING("international_open_bidding"), // Đấu thầu rộng rãi quốc tế
    DOMESTIC_LIMITED_BIDDING("domestic_limited_bidding"), // Đấu thầu hạn chế trong nước
    INTERNATIONAL_LIMITED_BIDDING("international_limited_bidding"),// Đấu thầu hạn chế quốc tế
    APPOINTING_DOMESTIC_CONTRACTOR("appointing_domestic_contractor"), // Chỉ định nhà thầu trong nước
    APPOINTING_FOREIGN_CONTRACTOR("appointing_foreign_contractor"), // Chỉ định nhà thầu quốc tế
    DOMESTIC_NORMAL_COMPETITIVE_OFFER("domestic_normal_competitive_offer"), // Chào hàng cạnh tranh thông thường trong nước
    REGULAR_FOREIGN_COMPETITIVE_OFFER("regular_foreign_competitive_offer"), // Chào hàng cạnh tranh thông thường quốc tế
    DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER("domestic_short_term_competitive_offer"), // Chào hàng cạnh tranh rút gọn trong nước
    INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER("international_short_term_competitive_offer"), // Chào hàng cạnh tranh rút gọn quốc tế
    DIRECT_PURCHASE("direct_purchase"), // Mua sắm trực tiếp
    SELF_ACTUALIZATION("self_actualization"), // Tự thực hiện
    DIRECT_NEGOTIATE("direct_negotiate"), // Đàm phán trực tiếp
    DIRECT_NEGOTIATE_LESS_50("direct_negotiate_less_50"), // Đàm phán trực tiếp dưới 50tr
//    CONTRACT_EXTENSION("contract_extension"),
//    ADDITIONAL_CONTRACT("additional_contract"),
    EXTENSION_AND_ADDITIONAL_CONTRACT("extension_and_additional_contract"), // Gia hạn bổ sung hợp đồng
    COMPARE_COMPETITIVE_QUOTE("compare_competitive_quote"), // So sánh báo giá cạnh tranh
    SIGN_CONTRACT_UNDER_FRAMEWORK_AGREEMENT("sign_contract_under_framework_agreement"); // Ký hợp đồng theo thỏa thuận khung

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
