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
public class ItemOriginDto {
    private Long id;
    private String code;
    private Long originId;
    private Long placeOfOriginId;
    private String model;
    private Long itemId;
}
