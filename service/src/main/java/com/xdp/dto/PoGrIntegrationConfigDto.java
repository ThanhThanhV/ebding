package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PoGrIntegrationConfigDto {
    private String id;
    private Long companyId;
    private Integer integratePoGr;
    private String integratePoGrLabel;
    private String note;
    private String defaultScmType;
    private String defaultScmPurchaseType;
    private String updateBy;
    private Instant modifiedDate;
}
