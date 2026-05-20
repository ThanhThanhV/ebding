package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EmailTemplateDto {
    private String id;
    private String templateCode;
    private long companyId;
    private String application;
    private String code;
    private String locale;
    private String action;
    private String channel;
    private String title;
    private String content;
    private Integer status;
    private String typeMail; // auto or manual
    private List<String> emailGroup;
    private List<String> cc;
    private String impact;
}
