package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class RoleCloneOrGetCommand {
    private String code;
    private String name;
    private String refType;
    private String refId;
    private String type;
    private String application;
//    private Boolean policyData = true;
}
