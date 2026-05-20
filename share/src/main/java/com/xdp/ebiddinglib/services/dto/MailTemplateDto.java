package com.xdp.ebiddinglib.services.dto;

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
public class MailTemplateDto {
    private String id;
    private long companyId;
    private String application;
    private String code;
    private String locale;
    private String action;
    private String channel;
    private String title;
    private String content;
    private Integer status;
}
