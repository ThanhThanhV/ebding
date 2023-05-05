package com.xdp.bsrlib.utils.enums;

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

    public static HashMap<String, List<String>> mapGroup() {
        return new HashMap<>() {{
            put(request_for_quotation.name(), List.of(
                    ImpactCodeEnum.RFQ.name(),
                    ImpactCodeEnum.QUOTATION.name()
            ));
            put(policy_and_deploy.name(), List.of(
                    ImpactCodeEnum.TEAM_TYPE_EXPERT.name(),
                    ImpactCodeEnum.TEAM_TYPE_EXPERT_LCNT_RESULT.name(),
                    ImpactCodeEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.name(),
                    ImpactCodeEnum.TEAM_TYPE_EXPERTISE_HSMT.name(),
                    ImpactCodeEnum.TEAM_TYPE_NEGOTIATE.name(),
                    ImpactCodeEnum.TEAM_TYPE_WRITE_HSMT.name(),
                    ImpactCodeEnum.TEAM_TYPE_WRITE_HSYC.name()
            ));
            put(policy_and_deploy_PR.name(), List.of(
                    ImpactCodeEnum.TEAM_TYPE_EXPERTISE_ESTIMATES.name()
            ));
            put(bidding_package_letter.name(), List.of(
                    ImpactCodeEnum.CVMT.name(),
                    ImpactCodeEnum.CVMT.name(),
                    ImpactCodeEnum.CVGH.name()
            ));
            put(tender_notice.name(), List.of(
                    ImpactCodeEnum.TBMT.name()
            ));
            put(clarify_bidding_document.name(), List.of(
                    ImpactCodeEnum.HSMT_QUESTION.name(),
                    ImpactCodeEnum.HSMT_ANSWER.name(),
                    ImpactCodeEnum.HSDT_QUESTION.name(),
                    ImpactCodeEnum.HSDT_ANSWER.name()
            ));
            put(portal.name(), List.of(
                    ImpactCodeEnum.CREATE_ACCOUNT.name()
            ));
        }};
    }
}
