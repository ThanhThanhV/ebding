package com.xdp.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BusinessSectorDto {
    private Long id;
    private String code;
    @Column(columnDefinition = "varchar(1000)")
    private String name;
    @Column(columnDefinition = "varchar(1000)")
    private String description;
    private Integer status;
}
