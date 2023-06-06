package com.xdp.ebiddinglib.utils.enums;

import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;

@Getter
public enum MailTemplateEnum {

    PAD("notice_func_deploy_team"),
    request_for_quotation("bsr.request_for_quotation"),
    policy_and_deploy("bsr.policy_and_deploy"), // Thẩm định dự toán
    policy_and_deploy_PR("bsr.policy_and_deploy_PR"), // Soạn thảo HSMT/HSYC
    bidding_package_letter("bsr.bidding_package_letter"), // Thẩm định HSMT
    situation_adjusted_cost_estimated("bsr.situation_adjusted_cost_estimated"), // Thẩm định HSMT
    situation_invtation_price_negotiation("bsr.situation_invtation_price_negotiation"), // Thẩm định HSMT
    situation_requotation("bsr.situation_requotation"), // Thẩm định HSMT
    report_of_negotiation("bsr.report_of_negotiation"), // Thẩm định HSMT
    situation_cancel_bid("bsr.situation_cancel_bid"), // Thẩm định HSMT
    presended_result_evaluated_technicaldoc("bsr.presended_result_evaluated_technicaldoc"), // Thẩm định HSMT
    presended_result_vendorselection("bsr.presended_result_vendorselection"), // Thẩm định HSMT
    bidding_package("bsr.bidding_package"), // Thẩm định HSMT
    evaluating("bsr.evaluating"), // Thẩm định HSMT
    tender_notice("bsr.tender_notice"), // Thẩm định HSMT
    clarify_bidding_document("bsr.clarify_bidding_document"), // Thẩm định HSMT
    portal("bsr.portal"), // Thẩm định HSMT
    ; // Phê duyệt kết quả LCNT

    private final String value;

    MailTemplateEnum(String value) {
        this.value = value;
    }

    public static Stream<GroupMailEnum> stream() {
        return Stream.of(GroupMailEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for (MailTemplateEnum s : values()) {
            res.put(s.name(), s.getValue());
        }
        return res;
    }

    public static List<String> getNames() {
        List<String> res = new ArrayList<>();
        for (MailTemplateEnum s : values()) {
            res.add(s.name());
        }
        return res;
    }

    public static HashMap<String, List<HashMap<String, String>>> mapGroup() {
        return new HashMap<>() {{
            put(request_for_quotation.name(), List.of(
                    ImpactCodeEnum.RFQ.getValue(ImpactCodeEnum.RFQ.name()),
                    ImpactCodeEnum.QUOTATION.getValue(ImpactCodeEnum.QUOTATION.name())
            ));
            put(policy_and_deploy.name(), List.of(
                    ImpactCodeEnum.TEAM_TYPE_EXPERT.getValue(ImpactCodeEnum.TEAM_TYPE_EXPERT.name()),
                    ImpactCodeEnum.TEAM_TYPE_EXPERT_LCNT_RESULT_AUTO.getValue(ImpactCodeEnum.TEAM_TYPE_EXPERT_LCNT_RESULT_AUTO.name()),
                    ImpactCodeEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.getValue(ImpactCodeEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.name()),
                    ImpactCodeEnum.TEAM_TYPE_EXPERTISE_HSMT.getValue(ImpactCodeEnum.TEAM_TYPE_EXPERTISE_HSMT.name()),
                    ImpactCodeEnum.TEAM_TYPE_NEGOTIATE.getValue(ImpactCodeEnum.TEAM_TYPE_NEGOTIATE.name()),
                    ImpactCodeEnum.TEAM_TYPE_WRITE_HSMT.getValue(ImpactCodeEnum.TEAM_TYPE_WRITE_HSMT.name()),
                    ImpactCodeEnum.TEAM_TYPE_WRITE_HSYC.getValue(ImpactCodeEnum.TEAM_TYPE_WRITE_HSYC.name()),
                    ImpactCodeEnum.TEAM_TYPE_POADEPLOY.getValue(ImpactCodeEnum.TEAM_TYPE_POADEPLOY.name()),
                    ImpactCodeEnum.TEAM_TYPE_EXPERTISE_PR.getValue(ImpactCodeEnum.TEAM_TYPE_EXPERTISE_PR.name()),
                    ImpactCodeEnum.TEAM_TYPE_VSPLAN_PENDING.getValue(ImpactCodeEnum.TEAM_TYPE_VSPLAN_PENDING.name()),
                    ImpactCodeEnum.TEAM_TYPE_VSPLAN.getValue(ImpactCodeEnum.TEAM_TYPE_VSPLAN.name())
            ));
            put(policy_and_deploy_PR.name(), List.of(
                    ImpactCodeEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.getValue(ImpactCodeEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.name())

            ));
            put(policy_and_deploy_PR.name(), List.of(
                    ImpactCodeEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.getValue(ImpactCodeEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.name())
            ));
            put(bidding_package_letter.name(), List.of(
                    ImpactCodeEnum.CVMT.getValue(ImpactCodeEnum.CVMT.name()),
                    ImpactCodeEnum.TBMT_SCHEDULE.getValue(ImpactCodeEnum.TBMT_SCHEDULE.name()),
                    ImpactCodeEnum.CVGH.getValue(ImpactCodeEnum.CVGH.name()),
                    ImpactCodeEnum.CVCG_MANUAL.getValue(ImpactCodeEnum.CVCG_MANUAL.name()),
                    ImpactCodeEnum.CVCG_SCHEDULE.getValue(ImpactCodeEnum.CVCG_SCHEDULE.name()),
                    ImpactCodeEnum.CVGH.getValue(ImpactCodeEnum.CVGH.name())
            ));
            put(tender_notice.name(), List.of(
                    ImpactCodeEnum.TBMT_MANUAL.getValue(ImpactCodeEnum.TBMT_MANUAL.name())
            ));
            put(clarify_bidding_document.name(), List.of(
                    ImpactCodeEnum.HSMT_QUESTION.getValue(ImpactCodeEnum.HSMT_QUESTION.name()),
                    ImpactCodeEnum.HSMT_ANSWER.getValue(ImpactCodeEnum.HSMT_ANSWER.name()),
                    ImpactCodeEnum.HSDT_QUESTION.getValue(ImpactCodeEnum.HSDT_QUESTION.name()),
                    ImpactCodeEnum.HSDT_ANSWER.getValue(ImpactCodeEnum.HSDT_ANSWER.name())
            ));
            put(portal.name(), List.of(
                    ImpactCodeEnum.CREATE_ACCOUNT.getValue(ImpactCodeEnum.CREATE_ACCOUNT.name())
            ));

            put(situation_adjusted_cost_estimated.name(), List.of(
                    ImpactCodeEnum.ADJUST.getValue(ImpactCodeEnum.ADJUST.name())
            ));

            put(situation_invtation_price_negotiation.name(), List.of(
                    ImpactCodeEnum.CVDP.getValue(ImpactCodeEnum.CVDP.name())
            ));

            put(situation_requotation.name(), List.of(
                    ImpactCodeEnum.CVMCLG.getValue(ImpactCodeEnum.CVMCLG.name())
            ));
            put(report_of_negotiation.name(), List.of(
                    ImpactCodeEnum.BBDP.getValue(ImpactCodeEnum.BBDP.name())
            ));
            put(situation_cancel_bid.name(), List.of(
                    ImpactCodeEnum.CANCEL_BIDDING.getValue(ImpactCodeEnum.CANCEL_BIDDING.name()),
                    ImpactCodeEnum.CANCEL_BIDDING_REOPEN_BIDDING.getValue(ImpactCodeEnum.CANCEL_BIDDING_REOPEN_BIDDING.name()),
                    ImpactCodeEnum.TBMT_MANUAL.getValue(ImpactCodeEnum.TBMT_MANUAL.name())
            ));
            put(presended_result_evaluated_technicaldoc.name(), List.of(
                    ImpactCodeEnum.VENDOR_FAIL.getValue(ImpactCodeEnum.VENDOR_FAIL.name()),
                    ImpactCodeEnum.VENDOR_PASS.getValue(ImpactCodeEnum.VENDOR_PASS.name())
            ));
            put(presended_result_vendorselection.name(), List.of(
                    ImpactCodeEnum.NOTICE_ESTIMATE.getValue(ImpactCodeEnum.NOTICE_ESTIMATE.name()),
                    ImpactCodeEnum.VENDOR_WON.getValue(ImpactCodeEnum.VENDOR_WON.name()),
                    ImpactCodeEnum.VENDOR_LOSE.getValue(ImpactCodeEnum.VENDOR_LOSE.name())
            ));
            put(bidding_package.name(), List.of(
                    ImpactCodeEnum.CREATE_BIDDING.getValue(ImpactCodeEnum.CREATE_BIDDING.name())
            ));
            put(evaluating.name(), List.of(
                    ImpactCodeEnum.CREATE_BIDDING.getValue(ImpactCodeEnum.CREATE_BIDDING.name()),
                    ImpactCodeEnum.PACKAGING_EVALUATE.getValue(ImpactCodeEnum.PACKAGING_EVALUATE.name()),
                    ImpactCodeEnum.TEAM_TYPE_EXPERT_LCNT_RESULT_SCHEDULE.getValue(ImpactCodeEnum.TEAM_TYPE_EXPERT_LCNT_RESULT_SCHEDULE.name())
            ));

        }};
    }
}
