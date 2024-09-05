package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EmailConfigCreateCommand implements Serializable {
    @NotNull
    private String application;
    @NotNull
    private String tempCode; // ma mau mail
    @NotNull
    private String tempAction; // action mau mail
    @NotNull
    List<FieldCommand> fields; // danh sach field
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class FieldCommand implements Serializable {
        private String field;
        private String fieldName; // ten truong
    }
}