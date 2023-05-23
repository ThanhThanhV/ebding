package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EmailTemplateCommand {
    private String typeMail; // auto or manual
    private String channel;
    private List<String> emailGroup;
    private List<String> cc;
    private String locale;
    private String code;
    private String action;
    private String impact;
    private String title;
    private String application;
    private String content;
    private Integer status;
    private Long companyId;
}
