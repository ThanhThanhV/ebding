package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class DocumentDto {
    private String id;
    private String application;
    private String refType;
    private String refId;
    private String contentType;
    private String contentId;
    private Integer status;
    private Integer name;
}
