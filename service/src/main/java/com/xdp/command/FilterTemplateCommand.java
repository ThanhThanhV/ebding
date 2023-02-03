package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.Date;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class FilterTemplateCommand implements Serializable {
    private String id;
    private Set<String> type;
    private Set<String> form;
    private Set<String> method;
    private String role;
    private String language;
    private Integer status;
    private Date start;
    private Date end;
    private Set<String> biddingType;
    private String evaluateTechMethod;
    private Set<String> evaluateFinanceMethod;
}
