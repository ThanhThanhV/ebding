package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class TemplateGroupUpdateCommand implements Serializable {
    private String code;
    private String functionGroup;
    private String description;
    private String type;
    private Integer status;
}
