package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum SyncStatusEnum {
    NOT_SYNC("not_sync");

    private final String value;

    SyncStatusEnum(String value){
        this.value = value;
    }

    public static Stream<SyncStatusEnum> stream() {
        return Stream.of(SyncStatusEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(SyncStatusEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
