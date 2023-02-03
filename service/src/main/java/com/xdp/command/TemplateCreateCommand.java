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
public class TemplateCreateCommand implements Serializable {
    private String type;
    private String form;
    private String method;
    private String role;
    private String language;
    private String attachmentId;
    private Date startDate;
//    private Date endDate;
    private String templateGroupId;
    private String name;
    private Set<String> biddingType;
    private String evaluateTechMethod;
    private String evaluateFinanceMethod;
}
