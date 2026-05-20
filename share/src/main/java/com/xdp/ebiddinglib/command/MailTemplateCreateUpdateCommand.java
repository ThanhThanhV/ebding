package com.xdp.ebiddinglib.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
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
