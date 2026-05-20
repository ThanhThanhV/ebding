package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class TemplateDto {
    private String type;
    private String name;
    private String form;
    private String method;
    private String role;
    private String language;
    private Instant createDate;
    private String biddingType;
    private String evaluateTechMethod;
    private String evaluateFinanceMethod;
}
