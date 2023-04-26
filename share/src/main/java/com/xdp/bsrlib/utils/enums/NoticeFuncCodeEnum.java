package com.xdp.bsrlib.utils.enums;

import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;

@Getter
public enum NoticeFuncCodeEnum {
    ESTIMATE("notice_func_estimate"),
    PACKAGE("notice_func_package"),
    DEPLOY_TEAM("notice_func_deploy_team"),
    WRITE_INVITATION_BRIEF("notice_func_write_invitation_brief"),
    SIGNING_PLAN("notice_func_signing_plan"),
    APPROVE_PLAN("notice_func_approve_plan"),
    PUBLISH_INVITATION("notice_func_publish_invitation"),
    EVALUATE_BRIEF("notice_func_evaluate_brief"),
    APPROVE_SELECTION_VENDOR_RESULT("notice_func_approve_selection_vendor_result");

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

    public static List<String> getNameList() {
        List<String> res = new ArrayList<>();
        for(NoticeFuncCodeEnum s : values()){
            res.add(s.name());
        }
        return res;
    }
}
