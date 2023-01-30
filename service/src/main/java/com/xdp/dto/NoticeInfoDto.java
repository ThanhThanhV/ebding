package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class NoticeInfoDto {
    private String title;
    private String content;
    private Map<String, String> users;
    private Map<String, Object> mapper;
}
