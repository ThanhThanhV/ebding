package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;

@Getter
public enum AppraisalPurchasePlanContentEnum {
    BIDDING_PACKAGE_NAME("bidding_package_name"),
    COST_ESTIMATE("cost_estimate"),
    FUNDING_SOURCE("funding_source"),
    FORMALITY_VENDOR_SELECTION("formality_vendor_selection"),
    METHOD_VENDOR_SELECTION("method_vendor_selection"),
    FORMALITY_CONTRACT("formality_contract"),
    PROGRESS_DEPLOYMENT_PLAN("progress_deployment_plan");
    private final String value;

    AppraisalPurchasePlanContentEnum(String value){
        this.value = value;
    }

    public static Stream<AppraisalPurchasePlanContentEnum> stream() {
        return Stream.of(AppraisalPurchasePlanContentEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(AppraisalPurchasePlanContentEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
