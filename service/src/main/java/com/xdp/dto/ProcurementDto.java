package com.xdp.dto;

import lombok.Data;

@Data
public class ProcurementDto {
    private Long id;
    private String code;
    private String name;
    private String type;
    private String masterType;
    private String sheetCode;
    private Integer status;
    private Integer displayIndex;
}