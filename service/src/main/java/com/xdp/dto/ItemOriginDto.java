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
public class ItemOriginDto {
    private Long id;
    private String code;
    private Long originId;
    private Long placeOfOriginId;
    private String model;
    private Long itemId;
}
