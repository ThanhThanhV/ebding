package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum BiddingPackageTypeEnum {
    BP_TYPE_SERVICE("bidding_package_type_service"),
    BP_TYPE_ADVISORY("bidding_package_type_advisory"),
    BP_TYPE_NON_ADVISORY("bidding_package_type_none_advisory"),
    BP_TYPE_GOODS("bidding_package_type_goods"),
    BP_TYPE_MIXED("bidding_package_type_mixed"),
    BP_TYPE_CONSTRUCTION("bidding_package_type_construction"),
    BP_TYPE_PURCHASE_REGULAR("PURCHASE_REGULAR"),
    BP_TYPE_OTHER("bidding_package_type_other");

    private final String value;

    BiddingPackageTypeEnum(String value){
        this.value = value;
    }

    public static Stream<BiddingPackageTypeEnum> stream() {
        return Stream.of(BiddingPackageTypeEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(BiddingPackageTypeEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
