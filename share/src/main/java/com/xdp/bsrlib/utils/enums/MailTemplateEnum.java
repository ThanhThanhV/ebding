package com.xdp.bsrlib.utils.enums;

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

    public static HashMap<String, List<HashMap<String, HashMap<String, String>>>> mapGroup() {
        return new HashMap<>() {{
            put(request_for_quotation.name(), List.of(
                    ImpactCodeEnum.RFQ.getList(),
                    ImpactCodeEnum.QUOTATION.getList()
            ));
            put(policy_and_deploy.name(), List.of(
                    ImpactCodeEnum.TEAM_TYPE_EXPERT.getList(),
                    ImpactCodeEnum.TEAM_TYPE_EXPERT_LCNT_RESULT.getList(),
                    ImpactCodeEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.getList(),
                    ImpactCodeEnum.TEAM_TYPE_EXPERTISE_HSMT.getList(),
                    ImpactCodeEnum.TEAM_TYPE_NEGOTIATE.getList(),
                    ImpactCodeEnum.TEAM_TYPE_WRITE_HSMT.getList(),
                    ImpactCodeEnum.TEAM_TYPE_WRITE_HSYC.getList()
            ));
            put(policy_and_deploy_PR.name(), List.of(
                    ImpactCodeEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.getList()
            ));
            put(bidding_package_letter.name(), List.of(
                    ImpactCodeEnum.CVMT.getList(),
                    ImpactCodeEnum.CVMT.getList(),
                    ImpactCodeEnum.CVGH.getList()
            ));
            put(tender_notice.name(), List.of(
                    ImpactCodeEnum.TBMT.getList()
            ));
            put(clarify_bidding_document.name(), List.of(
                    ImpactCodeEnum.HSMT_QUESTION.getList(),
                    ImpactCodeEnum.HSMT_ANSWER.getList(),
                    ImpactCodeEnum.HSDT_QUESTION.getList(),
                    ImpactCodeEnum.HSDT_ANSWER.getList()
            ));
            put(portal.name(), List.of(
                    ImpactCodeEnum.CREATE_ACCOUNT.getList()
            ));
        }};
    }
}
