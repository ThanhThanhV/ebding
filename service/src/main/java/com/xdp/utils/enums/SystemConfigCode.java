package com.xdp.utils.enums;

import lombok.Getter;

@Getter
public enum SystemConfigCode {
    BUYER("BUYER"),
    REQUESTER("REQUESTER"),
    TEAM_TYPE_WRITE_HSMT("TEAM_TYPE_WRITE_HSMT"),
    TEAM_TYPE_WRITE_HSYC("TEAM_TYPE_WRITE_HSYC"),
    TEAM_TYPE_EXPERTISE_ESTIMATES("TEAM_TYPE_EXPERTISE_ESTIMATES"),
    TEAM_TYPE_EXPERTISE_HSMT("TEAM_TYPE_EXPERTISE_HSMT"),
    TEAM_TYPE_EXPERT("TEAM_TYPE_EXPERT"),
    TEAM_TYPE_NEGOTIATE("TEAM_TYPE_NEGOTIATE"),
    TEAM_TYPE_EXPERT_LCNT_RESULT("TEAM_TYPE_EXPERT_LCNT_RESULT");

    private final String value;
    SystemConfigCode(String value){
        this.value = value;
    }
}
