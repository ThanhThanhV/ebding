package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.*;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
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
    @Slf4j
    public static class Scope {
        private String code;
        private String name;
        private List<String> actions;
    }
}
