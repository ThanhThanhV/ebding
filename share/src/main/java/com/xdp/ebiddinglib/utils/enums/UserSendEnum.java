package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.stream.Stream;

@Getter
public enum UserSendEnum {

    RFQ("MAIL_VENDOR", "email nhà thầu", "LEAD_KTKH", "Trưởng ban KTKH"),
    QUOTATION("ESTIMATOR", "Người lập dự toán", null, null),
    TEAM_TYPE_EXPERT("TEAM_TYPE_EXPERT", "Thành viên tổ chuyên gia", "BUYER", "Buyer gói thầu"),
    TEAM_TYPE_EXPERT_LCNT_RESULT_AUTO("TEAM_TYPE_EXPERT_LCNT_RESULT", "Thành viên Tổ thẩm định kết quả lựa chọn nhà thầu", null, null),
    TEAM_TYPE_EXPERTISE_ESTIMATES("TEAM_TYPE_EXPERTISE_ESTIMATES", "Thành viên tổ thẩm định dự toán", "LEAD_DVMHG", "Trưởng ban DVMHG"),
    TEAM_TYPE_EXPERTISE_HSMT("TEAM_TYPE_EXPERTISE_HSMT", "Thành viên Tổ thẩm định hồ sơ mời thầu", null, null),
    TEAM_TYPE_NEGOTIATE("TEAM_TYPE_NEGOTIATE", "Thành viên tổ đàm phán", null, null),
    TEAM_TYPE_WRITE_HSMT("TEAM_TYPE_WRITE_HSMT", "Thành viên tổ soạn thảo HSMT", null, null),
    TEAM_TYPE_WRITE_HSYC("TEAM_TYPE_WRITE_HSYC", "Thành viên tổ soạn thảo HSYC", null, null),
    CVMT("VENDOR_SHORT_LIST", "Email nhà thầu được chọn vào danh sách ngắn", "BUYER", "Buyer gói thầu"),
    CVCG("VENDOR_SHORT_LIST", "Email nhà thầu được chọn vào danh sách ngắn", "BUYER", "Buyer gói thầu"),
    ADJUST_BUYER("ESTIMATOR", "Người lập dự toán (gói thầu có thể tạo từ n PR thì có 1 hoặc n NLDT (BUYER))", "BUYER", "Buyer gói thầu"),
    ADJUST_LEAD("ESTIMATOR", "Người lập dự toán (gói thầu có thể tạo từ n PR thì có 1 hoặc n NLDT (LEAD_KTKH))", "LEAD_KTKH", "Trưởng ban KTKH"),
    CVDP("CHOOSE_VENDOR", "Email nhà thầu được chọn đàm phán", null, null),
    CVMCLG("REOFFER_VENDOR", "Email nhà thầu được chọn mời chào lại giá", null, null),
    TBMT("MEMBER_TENDOR_NOTICE", "Email của thành viên được chọn khi tạo thông báo mời thầu", null, null),
    CVGH("MEMBER_TENDOR_NOTICE", "Email của thành viên được chọn khi tạo thông báo mời thầu", null, null),
    BBDP("BBDP_VENDOR", "Email nhà thầu trong biên bản đàm phán", null, null),
    HSMT_QUESTION("BUYER", "Buyer gói thầu", "TEAM_TYPE_WRITE_HSMT", "Thành viên tổ soạn thảo HSMT"),
    HSMT_ANSWER("VENDOR_BUY_HSMT", "Email các nhà thầu đã mua HSMT", "BUYER", "Buyer gói thầu"),
    HSDT_QUESTION("BUYER", "Buyer gói thầu", null, null),
    HSDT_ANSWER("VENDOR_SEND_QUESTION", "Email các nhà thầu gửi câu hỏi làm rõ HSDT", null, null),
    TBHT("MEMBER_TENDOR_NOTICE", "Email của thành viên được chọn khi tạo thông báo mời thầu", "BUYER", "Buyer gói thầu"),
    CANCEL_BIDDING_BUYER("DEPLOYMENT_TEAM", "Thành viên tổ triển khai (All tổ) của gói thầu (BUYER)", "BUYER", "Buyer gói thầu"),
    CANCEL_BIDDING_VENDOR("DEPLOYMENT_TEAM", "Thành viên tổ triển khai (All tổ) của gói thầu (VENDOR)", "VENDOR", "Nhà thầu"),
    CANCEL_BIDDING_REOPEN_BIDDING_BUYER("DEPLOYMENT_TEAM", "Thành viên tổ triển khai (All tổ) của gói thầu (BUYER)", "BUYER", "Buyer gói thầu"),
    CANCEL_BIDDING_REOPEN_BIDDING_VENDOR("DEPLOYMENT_TEAM", "Thành viên tổ triển khai (All tổ) của gói thầu (VENDOR)", "VENDOR", "Nhà thầu"),
    CREATE_ACCOUNT("VENDOR", "Email nhà thầu", null, null),
    VENDOR_PASS("VENDOR_LIST", "Email nhà thầu được chọn ở bảng danh sách", null, null),
    VENDOR_FAIL("VENDOR_LIST", "Email nhà thầu được chọn ở bảng danh sách", null, null),
    VENDOR_WON("VENDOR_LIST", "Email nhà thầu được chọn ở bảng danh sách", null, null),
    VENDOR_LOSE("VENDOR_LIST", "Email nhà thầu được chọn ở bảng danh sách", null, null),
    NOTICE_ESTIMATE_LEAD("ESTIMATOR", "Người lập dự toán (gói thầu có thể tạo từ n PR thì có 1 hoặc n NLDT(LEAD_KTKH))", "LEAD_KTKH", "Trưởng ban KTKH"),
    NOTICE_ESTIMATE_BUYER("ESTIMATOR", "Người lập dự toán (gói thầu có thể tạo từ n PR thì có 1 hoặc n NLDT(BUYER))", "BUYER", "Buyer gói thầu"),
    ;

    private final String cc;
    private final String ccName;
    private final String to;
    private final String toName;

    String copyright = "\u00a9 2003-2008 My Company. All rights reserved.";

    UserSendEnum(String to, String toName, String cc, String ccName) {
        this.cc = cc;
        this.ccName = ccName;
        this.to = to;
        this.toName = toName;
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
            map.put("ccName", s.getCcName());

            // get type
            map.put("to", s.getTo());
            map.put("toName", s.getToName());

            res.put(s.name(), map);
        }
        return res;
    }

    public HashMap<String, String> getValue(String key) {
        HashMap<String, String> map = new HashMap<>();
        for (UserSendEnum s : values()) {
            if (s.name().equals(key)) {
                map.put("cc", s.getCc());
                map.put("ccName", s.getCcName());
                // get type
                map.put("to", s.getTo());
                map.put("toName", s.getToName());

            }
        }
        return map;
    }
}
