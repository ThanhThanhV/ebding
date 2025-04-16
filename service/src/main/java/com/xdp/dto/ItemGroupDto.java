package com.xdp.dto;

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
public class ItemGroupDto {
    private Long id;
    private String code;
    private String name;
    private String description;
    private Integer status;
    private Integer itemLevel;
    private Long parentId;
}
