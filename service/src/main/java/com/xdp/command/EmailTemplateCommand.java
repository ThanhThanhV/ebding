package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EmailTemplateCommand {
    private String type; // auto or manual
    private String channel;
    private String emailGroup;
    private String locale;
    private String code;
    private String action;
    private String impact;
    private String title;
    private String application;
    private String content;
}
