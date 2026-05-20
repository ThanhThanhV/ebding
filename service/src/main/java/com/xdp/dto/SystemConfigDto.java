package com.xdp.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SystemConfigDto {
    private String id;
    private String application;
    private Integer status;
    private String createDate;
    private String createBy;
    private String updateDate;
    private String updateBy;
    private String content;

    public Object getContent() {
        try {
            if (this.content == null) {
                return null;
            }
            return new ObjectMapper().readValue(this.content, Object.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
