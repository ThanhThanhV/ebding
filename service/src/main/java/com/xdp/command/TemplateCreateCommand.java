package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class TemplateCreateCommand implements Serializable {
    private String type;
    private String form;
    private String method;
    private String role;
    private String language;
    private String attachmentId;
    private Instant startDate;
//    private Instant endDate;
    private String templateGroupId;
    private String name;
    private Set<String> biddingType;
    private String evaluateTechMethod;
    private String evaluateFinanceMethod;
}
