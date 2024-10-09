package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class ChangeContentCommand implements Serializable {
    @NotNull
    private String content;
    @NotNull
    private String originContent;
    @NotNull
    private String adjustContent;
    private String notes;
}
