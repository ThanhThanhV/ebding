package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class RoleCloneOrGetCommand {
    private String code;
    private String name;
    private String refType;
    private String refId;
    private String type;
    private String application;
//    private Boolean policyData = true;
}
