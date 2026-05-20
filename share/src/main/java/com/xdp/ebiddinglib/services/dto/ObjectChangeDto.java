package com.xdp.ebiddinglib.services.dto;

import lombok.*;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class ObjectChangeDto {
    private String oldValue;
    private String newValue;
    private String action;
    private String fieldName;
}
