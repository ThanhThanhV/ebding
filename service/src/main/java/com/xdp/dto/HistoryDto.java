package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.*;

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
    @JsonIgnore
    private String content;
//    private Map<String, Object> contentJson;
    private String action;
    private String createDate;
    private String createBy;
    private String parentRef;
    private String evaluationName;

    public List<Object> getContentJon() {
        try {
            if (this.content == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.content, Object[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
