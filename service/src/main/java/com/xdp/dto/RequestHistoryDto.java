package com.xdp.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdp.lib.utils.MapperUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import com.google.gson.Gson;

import java.util.Arrays;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class RequestHistoryDto {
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
    private String payload;
    private String ref;
    private String state;
    private String notes;
    private String code;

    public Object getNotes() {
        try {
            if (this.notes == null) {
                return null;
            }
//            return Arrays.asList(new ObjectMapper().readValue(this.notes, EOStepDto[].class));
            return Arrays.asList(new Gson().fromJson(this.notes, EOStepDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
