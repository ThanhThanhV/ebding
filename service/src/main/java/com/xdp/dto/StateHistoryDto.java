package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class StateHistoryDto {
    private String companyId;
    private String application;
    private String refType; // EntityClass
    private String refId; // EntityId
    private String type; // CHANGE_STATE
    private String state; // State
    private String executedPerson; // Id của user thực hiện
    private Date executedAt; // thoi gian thực hiện
    private String evaluationName;
    @JsonIgnore
    private String content; // thoi gian thực hiện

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
