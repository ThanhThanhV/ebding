package com.xdp.bsrlib.utils.enums;

import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;

@Getter
public enum NoticeFuncCodeEnum {
    PAD("notice_func_deploy_team"), // Trình phê duyệt các Tổ triển khai
    EA("notice_func_expertise_estimate"), // Thẩm định dự toán
    Bidoc("notice_func_write_invitation_brief"), // Soạn thảo HSMT/HSYC
    Ebidoc("notice_func_expertise_invitation_brief"), // Thẩm định HSMT
    PresVSP("notice_func_signing_plan"), // Trình phê duyệt KHLCNT
    SignVSP("notice_func_approve_plan"), // Phê duyệt KHLCNT
    Upnews("notice_func_publish_invitation"), // Đăng báo
    Sendinvi("notice_func_send_letter"), // Gửi công văn
    Bids("notice_func_evaluate_brief"), // Đánh giá HSDT
    Esbids("notice_func_expertise_brief"), // Thẩm định HSDT
    PresRes("notice_func_signing_selection_vendor_result"), // Trình kết quả LCNT
    SignRes("notice_func_approve_selection_vendor_result"); // Phê duyệt kết quả LCNT

    private final String value;

    NoticeFuncCodeEnum(String value){
        this.value = value;
    }

    public static Stream<NoticeFuncCodeEnum> stream() {
        return Stream.of(NoticeFuncCodeEnum.values());
    }

    public static HashMap<String, String> getList() {
        HashMap<String, String> res = new HashMap<>();
        for(NoticeFuncCodeEnum s : values()){
            res.put(s.name(), s.getValue());
        }
        return res;
    }

    public static List<String> getNames() {
        List<String> res = new ArrayList<>();
        for(NoticeFuncCodeEnum s : values()){
            res.add(s.name());
        }
        return res;
    }

    public static HashMap<String, List<String>> mapGroup() {
        return new HashMap<>() {{
            put(PAD.name(), List.of(BiddingTypeEnum.DOMESTIC_OPEN_BIDDING.name(),
                    BiddingTypeEnum.INTERNATIONAL_OPEN_BIDDING.name(),
                    BiddingTypeEnum.DOMESTIC_LIMITED_BIDDING.name(),
                    BiddingTypeEnum.INTERNATIONAL_LIMITED_BIDDING.name(),
                    BiddingTypeEnum.DOMESTIC_NORMAL_COMPETITIVE_OFFER.name(),
                    BiddingTypeEnum.REGULAR_FOREIGN_COMPETITIVE_OFFER.name(),
                    BiddingTypeEnum.DOMESTIC_SHORT_TERM_COMPETITIVE_OFFER.name(),
                    BiddingTypeEnum.INTERNATIONAL_SHORT_TERM_COMPETITIVE_OFFER.name()
            ));
            put(Bidoc.name(), List.of("value1"));
            put(Ebidoc.name(), List.of("value1"));
            put(PresVSP.name(), List.of("value1"));
            put(SignVSP.name(), List.of("value1"));
            put(Upnews.name(), List.of("value1"));
            put(Sendinvi.name(), List.of("value1"));
            put(Bids.name(), List.of("value1"));
            put(Esbids.name(), List.of("value1"));
            put(PresRes.name(), List.of("value1"));
            put(SignRes.name(), List.of("value1"));
        }};
    }
}
