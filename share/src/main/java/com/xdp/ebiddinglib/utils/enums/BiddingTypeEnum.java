package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;

@Getter
public enum BiddingTypeEnum {
    DOMESTIC_OPEN_BIDDING("Đấu thầu rộng rãi"),
    APPOINTING_DOMESTIC_CONTRACTOR("Chỉ định thầu thông thường"),
    DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER("Chào hàng cạnh tranh rút gọn"),
    PRIVATE_QUOTATION("Mua sắm nhỏ lẻ"),
    SHORT_TENDER("Chỉ định thầu rút gọn"),
    BIDDING("Đấu thầu rộng rãi"),
    COMPETITIVE_OFFER("Chào hàng cạnh tranh thông thường");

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
        return null; // You can fill this if needed
    }
}
