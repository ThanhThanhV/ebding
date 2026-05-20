package com.xdp.dto.dto_mapping_api;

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
public class ItemOrginDto {
    private Long id;
    private String code;
    // Id nguồn gốc xuất xứ
    private Long originId;
    // Id thương hiệu
    private Long placeOfOriginId;
    private String model;
    private Long itemId;

}
