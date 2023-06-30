package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.*;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PermissionDto {
    private String refType;
    private String refId;
    private String name;
    private List<Scope> scopes;
    private List<PermissionDto> childs;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class Scope {
        private String code;
        private String name;
        private List<String> actions;
    }
}
