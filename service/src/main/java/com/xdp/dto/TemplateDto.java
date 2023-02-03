package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class TemplateDto {
    private String type;
    private String name;
    private String form;
    private String method;
    private String role;
    private String language;
    private Date createDate;
    private String biddingType;
    private String evaluateTechMethod;
    private String evaluateFinanceMethod;
}
