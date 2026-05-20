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
public class FilterTemplateCommand implements Serializable {
    private String id;
    private Set<String> type;
    private Set<String> form;
    private Set<String> method;
    private String role;
    private String language;
    private Integer status;
    private Instant start;
    private Instant end;
    private Set<String> biddingType;
    private String evaluateTechMethod;
    private Set<String> evaluateFinanceMethod;
}
