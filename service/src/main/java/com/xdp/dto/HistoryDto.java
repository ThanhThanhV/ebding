package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class HistoryDto {
    private String id;
    private String application;
    private String refType;
    private String refId;
    private Integer status;
    private String content;
    private Map<String, Object> contentJson;
    private String action;
    private String createDate;
    private String createBy;
}
