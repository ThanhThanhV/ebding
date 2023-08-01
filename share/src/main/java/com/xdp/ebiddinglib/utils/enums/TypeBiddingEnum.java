package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum TypeBiddingEnum {
    SERVICE("service_bidding"),
    GOODS("goods_bidding");
    private final String value;
    TypeBiddingEnum(String value){
        this.value = value;
    }

    public static Stream<TypeBiddingEnum> stream() {
        return Stream.of(TypeBiddingEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(TypeBiddingEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }

}
