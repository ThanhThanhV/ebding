package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.time.Instant;
import java.util.List;
import java.util.Objects;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class StateHistoryDto {
    private String companyId;
    private String application;
    private String refType; // EntityClass
    private String refId; // EntityId
    private String type; // CHANGE_STATE
    private String state; // State
    private String executedPerson; // Id của user thực hiện
    private Instant executedAt; // thoi gian thực hiện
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
