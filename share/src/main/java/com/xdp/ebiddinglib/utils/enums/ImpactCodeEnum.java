package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum ImpactCodeEnum {
    RFQ("RFQ", "MANUAL", "REQUEST_OFFER"),
    QUOTATION("QUOTATION", "MANUAL", "OFFER"),
    TEAM_TYPE_EXPERT("TEAM_TYPE_EXPERT.APPROVED", "AUTO", "CHANGE_STATE"),
    TEAM_TYPE_EXPERT_LCNT_RESULT_AUTO("TEAM_TYPE_EXPERT_LCNT_RESULT.APPROVED", "AUTO", "CHANGE_STATE"),
    TEAM_TYPE_EXPERTISE_ESTIMATES("TEAM_TYPE_EXPERTISE_ESTIMATES.APPROVED", "AUTO", "CHANGE_STATE"),
    TEAM_TYPE_EXPERTISE_HSMT("TEAM_TYPE_EXPERTISE_HSMT.APPROVED", "AUTO", "CHANGE_STATE"),
    TEAM_TYPE_NEGOTIATE("TEAM_TYPE_NEGOTIATE.APPROVED", "AUTO", "CHANGE_STATE"),
    TEAM_TYPE_WRITE_HSMT("TEAM_TYPE_WRITE_HSMT.APPROVED", "AUTO", "CHANGE_STATE"),
    TEAM_TYPE_WRITE_HSYC("TEAM_TYPE_WRITE_HSYC.APPROVED", "AUTO", "CHANGE_STATE"),
    CVMT("CVMT", "MANUAL", "SEND_MAIL"),
    CVCG_MANUAL("CVCG", "MANUAL", "SEND_MAIL"),
    CVCG_SCHEDULE("CVCG", "SCHEDULE", "SEND_MAIL"),
    ADJUST("ADJUST", "AUTO", "CHANGE_STATE"),
    CVDP("CVDP", "MANUAL", "SEND_MAIL"),
    CVMCLG("CVMCLG", "MANUAL", "SEND_MAIL"),
    TBMT_MANUAL("TBMT", "MANUAL", "SEND_MAIL"),
    TBMT_SCHEDULE("TBMT", "SCHEDULE", "SEND_MAIL"),
    CVGH("CVGH", "MANUAL", "SEND_MAIL"),
    BBDP("BBDP", "MANUAL", "SEND_MAIL"),
    HSMT_QUESTION("HSMT_QUESTION", "AUTO", "SEND_QUESTION"),
    HSMT_ANSWER("HSMT_ANSWER", "AUTO", "SEND_ANSWER"),
    HSDT_QUESTION("HSDT_QUESTION", "AUTO", "SEND_QUESTION"),
    HSDT_ANSWER("HSDT_ANSWER", "AUTO", "SEND_ANSWER"),
    TBHT("TBHT", "MANUAL", "SEND_MAIL"),
    CANCEL_BIDDING("CANCEL_BIDDING", "AUTO", "CHANGE_STATE"),
    CANCEL_BIDDING_REOPEN_BIDDING("CANCEL_BIDDING_REOPEN_BIDDING", "AUTO", "CHANGE_STATE"),
    CREATE_ACCOUNT("CREATE_ACCOUNT", "AUTO", "CHANGE_STATE"),
    VENDOR_PASS("VENDOR_PASS", "MANUAL", "SEND_MAIL"),
    VENDOR_FAIL("VENDOR_FAIL", "MANUAL", "SEND_MAIL"),
    VENDOR_WON("VENDOR_WON", "MANUAL", "SEND_MAIL"),
    VENDOR_LOSE("VENDOR_LOSE", "MANUAL", "SEND_MAIL"),
    NOTICE_ESTIMATE("NOTICE_ESTIMATE", "AUTO", "CHANGE_STATE"),
    CREATE_BIDDING("CREATE_BIDDING", "SCHEDULE", "CREATE_BIDDING"),
    PACKAGING_EVALUATE("PACKAGING_EVALUATE", "SCHEDULE", "PACKAGING_EVALUATE"),
    TEAM_TYPE_EXPERT_LCNT_RESULT_SCHEDULE("TEAM_TYPE_EXPERT_LCNT_RESULT.APPROVED", "SCHEDULE", "LCNT_RESULT")
    ;

    private final String code;
    private final String type;
    private final String impact;

    ImpactCodeEnum(String code, String type, String impact) {
        this.code = code;
        this.type = type;
        this.impact = impact;
    }

    public static Stream<ImpactCodeEnum> stream() {
        return Stream.of(ImpactCodeEnum.values());
    }

    public HashMap<String, HashMap<String, String>> getList() {
        HashMap<String, HashMap<String, String>> res = new HashMap<>();
        for (ImpactCodeEnum s : values()) {

            // get code
            HashMap<String, String> map = new HashMap<>();
            map.put("code", s.getCode());

            // get type
            map.put("type", s.getType());

            // get impact
            map.put("impact", s.getImpact());

            res.put(s.name(), map);
        }
        return res;
    }

    public HashMap<String, String> getValue(String key) {
        HashMap<String, String> map = new HashMap<>();
        for (ImpactCodeEnum s : values()) {
            if (s.name().equals(key)) {
                map.put("code", s.getCode());
                // get type
                map.put("type", s.getType());
                // get impact
                map.put("impact", s.getImpact());

            }
        }
        return map;
    }
}
