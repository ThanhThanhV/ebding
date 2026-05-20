package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class TemplateGroupUpdateCommand implements Serializable {
    private String code;
    private String functionGroup;
    private String description;
    private String type;
    private Integer status;
}
