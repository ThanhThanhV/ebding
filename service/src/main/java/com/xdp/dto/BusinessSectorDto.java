package com.xdp.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BusinessSectorDto {
    private Long id;
    private String code;
    @Column(columnDefinition = "varchar(1000)")
    private String name;
    @Column(columnDefinition = "varchar(1000)")
    private String description;
    private Integer status;
}
