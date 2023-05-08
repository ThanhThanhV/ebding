package com.xdp.ebiddinglib.services.dto;

import lombok.*;
import lombok.extern.log4j.Log4j2;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class ObjectChangeDto {
    private String oldValue;
    private String newValue;
    private String action;
    private String fieldName;
}
