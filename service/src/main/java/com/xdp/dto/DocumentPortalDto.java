package com.xdp.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.lib.utils.MapperUtils;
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
public class DocumentPortalDto {
    private String id;
    private String type;
    private String application;
    private String refType;
    private String refId;
    private String contentType;
    private String contentId;
    private Integer status;
    private String name;
    private String session;
    private String createDate;
    private String createBy;
    private String updateDate;
    private String updateBy;
    private String ref;
    private String state;
    private String notes;
    private String code;
    private String approvalFileId;
    private Integer downCount;

    public Integer getDownCount() {
        if (downCount == null) return 0;
        return this.downCount;
    }
}
