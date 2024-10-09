package com.xdp.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BpUnusualSituationDto {
    private Long id;
    private String description;
    private String type;
    private String code;
    private String state;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
    private Long processInstanceId;

    //state le cua quy trinh
    private String bdnState;
    private String borrState;
    private String bplState;
    private String hslState;
    private String aidState;
}
