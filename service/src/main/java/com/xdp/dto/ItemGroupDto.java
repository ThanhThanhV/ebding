package com.xdp.dto;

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
public class ItemGroupDto {
    private Long id;
    private String code;
    private String name;
    private String description;
    private Integer status;
    private Integer itemLevel;
    private Long parentId;
}
