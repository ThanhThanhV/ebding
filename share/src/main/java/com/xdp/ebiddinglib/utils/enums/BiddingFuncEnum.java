package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum BiddingFuncEnum {
    FUNCT_CREATE_ORDER("bid_function_create_order"),
    FUNCT_PURCHASE_ORDER("bid_function_purchase_order"),
    FUNCT_DELIVERY_MANAGEMENT("bid_function_delivery_management"),
    FUNCT_ESTIMATION("bid_function_estimation"),
    FUNCT_PACKAGE("bid_function_package"),
    FUNCT_SELECTED_VENDOR("bid_function_select_vendor"),
    FUNCT_CREATE_POLICY("bid_function_create_policy"),
    FUNCT_CREATE_HSMT_HSDT("bid_function_create_hsmt_hsdt"),
    FUNCT_CREATE_BIDDING_DOCUMENT("bid_function_create_bidding_document"),
    FUNCT_CLARIFY_HSMT_HSDT("bid_function_clarify_hsmt_hsdt"),
    FUNCT_EXTEND_BIDDING("bid_function_extend_bidding"),
    FUNCT_OPEN_BIDDING("bid_function_open_bidding"),
    FUNCT_REQUEST_OPEN_BIDDING("bid_function_request_open_bidding"),
    FUNCT_EVALUATE_WHOLE_BRIEFCASE("bid_function_evaluate_whole_briefcase"),
    FUNCT_NEGOTIATION("bid_function_negotiation"),
    FUNCT_MAKE_REPORT("bid_function_make_report"),
    FUNCT_HANDLE_SITUATION("bid_function_handle_situation"),
    FUNCT_NOTICE("bid_function_notice"),
    FUNCT_CONTRACT("bid_function_contract"),
    FUNCT_APPRAISAL_REPORT("bid_function_appraisal_report"),
    // Regular functions
    FUNCT_PROCUREMENT_PLAN("bid_function_procurement_plan"),
    FUNCT_PROCUREMENT_MANAGEMENT("bid_function_procurement_management"),
    FUNCT_PROCUREMENT_REQUEST("bid_function_procurement_request"),
    FUNCT_BIDDING_VENDOR_SELECTION_RESULT("bid_function_bidding_vendor_selection_result"),
    FUNCT_BIDDING_VENDOR_SELECTION_EVALUATION("bid_function_bidding_vendor_selection_evaluation"),
    FUNCT_RFQ("bid_function_rfq"),
    FUNCT_CONTRACT_NEGOTIATION("bid_function_contract_negotiation"),
    FUNCT_CREATE_EVALUATION_REPORT("bid_function_create_evaluation_report"),
    ;

    private final String value;

    BiddingFuncEnum(String value){
        this.value = value;
    }

    public static Stream<BiddingFuncEnum> stream() {
        return Stream.of(BiddingFuncEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(BiddingFuncEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }
}
