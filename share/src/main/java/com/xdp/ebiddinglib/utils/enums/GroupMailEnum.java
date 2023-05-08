package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;

@Getter
public enum GroupMailEnum {
    PAD("notice_func_deploy_team"),
    request_for_quotation("bsr.request_for_quotation"),
    policy_and_deploy("bsr.policy_and_deploy"), // Thẩm định dự toán
    policy_and_deploy_PR("bsr.policy_and_deploy_PR"), // Soạn thảo HSMT/HSYC
    bidding_package_letter("bsr.bidding_package_letter"), // Thẩm định HSMT
    tender_notice("bsr.tender_notice"), // Thẩm định HSMT
    clarify_bidding_document("bsr.clarify_bidding_document"), // Thẩm định HSMT
    portal("bsr.portal"), // Thẩm định HSMT
    situation_adjusted_cost_estimated("bsr.situation_adjusted_cost_estimated"), // Thẩm định HSMT
    situation_invtation_price_negotiation("bsr.situation_invtation_price_negotiation"), // Thẩm định HSMT
    situation_requotation("bsr.situation_requotation"), // Thẩm định HSMT
    report_of_negotiation("bsr.report_of_negotiation"), // Thẩm định HSMT
    situation_cancel_bid("bsr.situation_cancel_bid"), // Thẩm định HSMT
    presended_result_evaluated_technicaldoc("bsr.presended_result_evaluated_technicaldoc"), // Thẩm định HSMT
    presended_result_vendorselection("bsr.presended_result_vendorselection"), // Thẩm định HSMT
    bidding_package("bsr.bidding_package"), // Thẩm định HSMT
    evaluating("bsr.evaluating"), // Thẩm định HSMT
    ; // Phê duyệt kết quả LCNT

    private final String value;

    GroupMailEnum(String value) {
        this.value = value;
    }

    public static Stream<GroupMailEnum> stream() {
        return Stream.of(GroupMailEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for (GroupMailEnum s : values()) {
            res.put(s.name(), s.getValue());
        }
        return res;
    }

    public static List<String> getNames() {
        List<String> res = new ArrayList<>();
        for (GroupMailEnum s : values()) {
            res.add(s.name());
        }
        return res;
    }

    public static HashMap<String, List<HashMap<String, String>>> mapGroup() {
        return new HashMap<>() {{
            put(request_for_quotation.name(), List.of(
                    UserSendEnum.RFQ.getValue(UserSendEnum.RFQ.name()),
                    UserSendEnum.QUOTATION.getValue(UserSendEnum.QUOTATION.name())
            ));
            put(policy_and_deploy.name(), List.of(
                    UserSendEnum.TEAM_TYPE_EXPERT.getValue(UserSendEnum.TEAM_TYPE_EXPERT.name()),
                    UserSendEnum.TEAM_TYPE_EXPERT_LCNT_RESULT_AUTO.getValue(UserSendEnum.TEAM_TYPE_EXPERT_LCNT_RESULT_AUTO.name()),
                    UserSendEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.getValue(UserSendEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.name()),
                    UserSendEnum.TEAM_TYPE_EXPERTISE_HSMT.getValue(UserSendEnum.TEAM_TYPE_EXPERTISE_HSMT.name()),
                    UserSendEnum.TEAM_TYPE_NEGOTIATE.getValue(UserSendEnum.TEAM_TYPE_NEGOTIATE.name()),
                    UserSendEnum.TEAM_TYPE_WRITE_HSMT.getValue(UserSendEnum.TEAM_TYPE_WRITE_HSMT.name()),
                    UserSendEnum.TEAM_TYPE_WRITE_HSYC.getValue(UserSendEnum.TEAM_TYPE_WRITE_HSYC.name())
            ));
            put(policy_and_deploy_PR.name(), List.of(
                    UserSendEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.getValue(UserSendEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.name())
            ));
            put(bidding_package_letter.name(), List.of(
                    UserSendEnum.CVMT.getValue(UserSendEnum.CVMT.name()),
                    UserSendEnum.CVCG.getValue(UserSendEnum.CVCG.name()),
                    UserSendEnum.CVGH.getValue(UserSendEnum.CVGH.name())
            ));
            put(tender_notice.name(), List.of(
                    UserSendEnum.TBMT.getValue(UserSendEnum.TBMT.name())
            ));
            put(clarify_bidding_document.name(), List.of(
                    UserSendEnum.HSMT_QUESTION.getValue(UserSendEnum.HSMT_QUESTION.name()),
                    UserSendEnum.HSMT_ANSWER.getValue(UserSendEnum.HSMT_ANSWER.name()),
                    UserSendEnum.HSDT_QUESTION.getValue(UserSendEnum.HSDT_QUESTION.name()),
                    UserSendEnum.HSDT_ANSWER.getValue(UserSendEnum.HSDT_ANSWER.name())
            ));
            put(portal.name(), List.of(
                    UserSendEnum.CREATE_ACCOUNT.getValue(UserSendEnum.CREATE_ACCOUNT.name())
            ));

            put(situation_adjusted_cost_estimated.name(), List.of(
                    UserSendEnum.ADJUST_BUYER.getValue(UserSendEnum.ADJUST_BUYER.name()),
                    UserSendEnum.ADJUST_LEAD.getValue(UserSendEnum.ADJUST_LEAD.name())
            ));

            put(situation_invtation_price_negotiation.name(), List.of(
                    UserSendEnum.CVDP.getValue(UserSendEnum.CVDP.name())
            ));

            put(situation_requotation.name(), List.of(
                    UserSendEnum.CVMCLG.getValue(UserSendEnum.CVMCLG.name())
            ));
            put(report_of_negotiation.name(), List.of(
                    UserSendEnum.BBDP.getValue(UserSendEnum.BBDP.name())
            ));
            put(situation_cancel_bid.name(), List.of(
                    UserSendEnum.TBHT.getValue(UserSendEnum.TBHT.name()),
                    UserSendEnum.CANCEL_BIDDING_BUYER.getValue(UserSendEnum.CANCEL_BIDDING_BUYER.name()),
                    UserSendEnum.CANCEL_BIDDING_VENDOR.getValue(UserSendEnum.CANCEL_BIDDING_VENDOR.name()),
                    UserSendEnum.CANCEL_BIDDING_REOPEN_BIDDING_BUYER.getValue(UserSendEnum.CANCEL_BIDDING_REOPEN_BIDDING_BUYER.name()),
                    UserSendEnum.CANCEL_BIDDING_REOPEN_BIDDING_VENDOR.getValue(UserSendEnum.CANCEL_BIDDING_REOPEN_BIDDING_VENDOR.name())
            ));
            put(presended_result_evaluated_technicaldoc.name(), List.of(
                    UserSendEnum.VENDOR_FAIL.getValue(UserSendEnum.VENDOR_FAIL.name()),
                    UserSendEnum.VENDOR_PASS.getValue(UserSendEnum.VENDOR_PASS.name())
            ));
            put(presended_result_vendorselection.name(), List.of(
                    UserSendEnum.NOTICE_ESTIMATE_BUYER.getValue(UserSendEnum.NOTICE_ESTIMATE_BUYER.name()),
                    UserSendEnum.NOTICE_ESTIMATE_LEAD.getValue(UserSendEnum.NOTICE_ESTIMATE_LEAD.name()),
                    UserSendEnum.VENDOR_WON.getValue(UserSendEnum.VENDOR_WON.name()),
                    UserSendEnum.VENDOR_LOSE.getValue(UserSendEnum.VENDOR_LOSE.name())
            ));
        }};
    }
}
