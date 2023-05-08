package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum PRTypeEnum {
    ZDV1("pr_type_zdv1"),
    ZDV2("pr_type_zdv2"),
    ZDV3("pr_type_zdv3"),
    ZDV4("pr_type_zdv4"),
    ZDVZ("pr_type_zdvz"),
    ZGC1("pr_type_zgc1"),
    ZGC3("pr_type_zgc3"),
    ZK11("pr_type_zk11"),
    ZK12("pr_type_zk12"),
    ZK21("pr_type_zk21"),
    ZLK1("pr_type_zlk1"),
    ZLK2("pr_type_zlk2"),
    ZLK3("pr_type_zlk3"),
    ZLK4("pr_type_zlk4"),
    ZSC1("pr_type_zsc1"),
    ZSC3("pr_type_zsc3"),
    ZSC4("pr_type_zsc4"),
    ZTS1("pr_type_zts1"),
    ZY21("pr_type_zy21");

    private final String value;

    PRTypeEnum(String value){
        this.value = value;
    }

    public static Stream<PRTypeEnum> stream() {
        return Stream.of(PRTypeEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(PRTypeEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
