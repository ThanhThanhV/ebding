package com.xdp.ebiddinglib.command;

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
public class MailTemplateCreateUpdateCommand {
    private String userId;
    private long companyId;
    private String channel;
    private String action;
    private String code;
    private String application;
    private String locale;
    private String title;
    private String content;
}
