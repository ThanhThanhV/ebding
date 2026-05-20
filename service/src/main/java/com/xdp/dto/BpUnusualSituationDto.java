package com.xdp.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BpUnusualSituationDto {
    private Long id;
    private String description;
    private String type;
    private String code;
    private String state;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    private Long processInstanceId;

    //state le cua quy trinh
    private String bdnState;
    private String borrState;
    private String bplState;
    private String hslState;
    private String aidState;
}
