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
public class PoGrIntegrationConfigHistoryDto {
    private String id;
    private String configId;
    private Instant actionTime;
    private String performerUid;
    private String performerName;
    private String performerEmail;
    private Integer oldValue;
    private String oldValueLabel;
    private Integer newValue;
    private String newValueLabel;
    private Integer oldAllowDirectPo;
    private String oldAllowDirectPoLabel;
    private Integer newAllowDirectPo;
    private String newAllowDirectPoLabel;
    private String note;
}
