package com.xdp.dto.dto_mapping_api;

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
