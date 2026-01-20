package com.xdp.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
public class BankDto {
    private Long id;
    private String code;
    private String name;
    private String shortName;
    private Integer status;
}