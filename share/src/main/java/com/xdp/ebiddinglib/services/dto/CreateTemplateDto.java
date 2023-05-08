package com.xdp.ebiddinglib.services.dto;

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
public class CreateTemplateDto {
    private String id;
    private Long companyId;
    private String code;
    private String locale;
    private String action;
    private String channel;
    private String title;
    private String content;
    private Integer status;
}
