package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum BiddingRegularFuncEnum {
    FUNCT_PROCUREMENT_PLAN("bid_function_procurement_plan"),
    FUNCT_PROCUREMENT_REQUEST("bid_function_procurement_request"),
    FUNCT_BIDDING_VENDOR_SELECTION_RESULT("bid_function_bidding_vendor_selection_result"),
    FUNCT_BIDDING_VENDOR_SELECTION_EVALUATION("bid_function_bidding_vendor_selection_evaluation"),
    FUNCT_RFQ("bid_function_rfq"),
    FUNCT_CONTRACT_NEGOTIATION("bid_function_contract_negotiation"),
    ;

    private final String value;

    BiddingRegularFuncEnum(String value){
        this.value = value;
    }

    public static Stream<BiddingRegularFuncEnum> stream() {
        return Stream.of(BiddingRegularFuncEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(BiddingRegularFuncEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }

}
