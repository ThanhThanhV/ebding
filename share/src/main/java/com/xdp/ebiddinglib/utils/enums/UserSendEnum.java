package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum UserSendEnum {
    RFQ("MAIL_VENDOR", "LEAD_KTKH"),
    QUOTATION("ESTIMATOR", null),
    TEAM_TYPE_EXPERT("TEAM_TYPE_EXPERT", "BUYER"),
    TEAM_TYPE_EXPERT_LCNT_RESULT_AUTO("TEAM_TYPE_EXPERT_LCNT_RESULT", "AUTO"),
    TEAM_TYPE_EXPERTISE_ESTIMATES("TEAM_TYPE_EXPERTISE_ESTIMATES", "LEAD_DVMHG"),
    TEAM_TYPE_EXPERTISE_HSMT("TEAM_TYPE_EXPERTISE_HSMT", null),
    TEAM_TYPE_NEGOTIATE("TEAM_TYPE_NEGOTIATE", null),
    TEAM_TYPE_WRITE_HSMT("TEAM_TYPE_WRITE_HSMT", null),
    TEAM_TYPE_WRITE_HSYC("TEAM_TYPE_WRITE_HSYC", null),
    CVMT("VENDOR_SHORT_LIST", "BUYER"),
    CVCG("VENDOR_SHORT_LIST", "BUYER"),
    ADJUST_BUYER("ESTIMATOR", "BUYER"),
    ADJUST_LEAD("ESTIMATOR", "LEAD_KTKH"),
    CVDP("CHOOSE_VENDOR", null),
    CVMCLG("REOFFER_VENDOR", null),
    TBMT("MEMBER_TENDOR_NOTICE", null),
    CVGH("MEMBER_TENDOR_NOTICE", null),
    BBDP("BBDP_VENDOR", null),
    HSMT_QUESTION("BUYER", "TEAM_TYPE_WRITE_HSMT"),
    HSMT_ANSWER("VENDOR_BUY_HSMT", "BUYER"),
    HSDT_QUESTION("BUYER", null),
    HSDT_ANSWER("VENDOR_SEND_QUESTION", null),
    TBHT("MEMBER_TENDOR_NOTICE", "BUYER"),
    CANCEL_BIDDING_BUYER("DEPLOYMENT_TEAM", "BUYER"),
    CANCEL_BIDDING_VENDOR("DEPLOYMENT_TEAM", "VENDOR"),
    CANCEL_BIDDING_REOPEN_BIDDING_BUYER("DEPLOYMENT_TEAM", "BUYER"),
    CANCEL_BIDDING_REOPEN_BIDDING_VENDOR("DEPLOYMENT_TEAM", "VENDOR"),
    CREATE_ACCOUNT("VENDOR", null),
    VENDOR_PASS("VENDOR_LIST", null),
    VENDOR_FAIL("VENDOR_LIST", null),
    VENDOR_WON("VENDOR_LIST", null),
    VENDOR_LOSE("VENDOR_LIST", null),
    NOTICE_ESTIMATE_LEAD("ESTIMATOR", "LEAD_KTKH"),
    NOTICE_ESTIMATE_BUYER("ESTIMATOR", "BUYER"),
    ;

    private final String cc;
    private final String bcc;

    UserSendEnum(String cc, String bcc) {
        this.cc = cc;
        this.bcc = bcc;
    }

    public static Stream<UserSendEnum> stream() {
        return Stream.of(UserSendEnum.values());
    }

    public HashMap<String, HashMap<String, String>> getList() {
        HashMap<String, HashMap<String, String>> res = new HashMap<>();
        for (UserSendEnum s : values()) {

            // get code
            HashMap<String, String> map = new HashMap<>();
            map.put("cc", s.getCc());

            // get type
            map.put("bcc", s.getBcc());

            res.put(s.name(), map);
        }
        return res;
    }

    public HashMap<String, String> getValue(String key) {
        HashMap<String, String> map = new HashMap<>();
        for (UserSendEnum s : values()) {
            if (s.name().equals(key)) {
                map.put("cc", s.getCc());
                // get type
                map.put("bcc", s.getBcc());

            }
        }
        return map;
    }
}
