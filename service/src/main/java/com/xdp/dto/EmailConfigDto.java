package com.xdp.dto;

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
public class EmailConfigDto {
    private String id;
    private String tempCode;
    private String application;
    private String field;
    private String fieldName;
    private String tempAction;
}
