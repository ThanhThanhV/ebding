package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum VendorSelectionMethodEnum {
    VSM_ONE_PHASE_ONE_BRIEFCASE("vsm_one_phase_one_briefcase"),
    VSM_ONE_PHASE_TWO_BRIEFCASE("vsm_one_phase_two_briefcase");
//    VSM_TWO_PHASE_ONE_BRIEFCASE("vsm_two_phase_one_briefcase"),
//    VSM_TWO_PHASE_TWO_BRIEFCASE("vsm_two_phase_two_briefcase"),
//    VSM_NON_APPLY("vsm_non_apply");

    private final String value;

    VendorSelectionMethodEnum(String value){
        this.value = value;
    }

    public static Stream<VendorSelectionMethodEnum> stream() {
        return Stream.of(VendorSelectionMethodEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(VendorSelectionMethodEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
