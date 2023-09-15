package com.xdp.dto;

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
public class StateHistoryDto {
    private String companyId;
    private String application;
    private String refType; // EntityClass
    private String refId; // EntityId
    private String type; // CHANGE_STATE
    private String state; // State
    private String executedPerson; // Id của user thực hiện
    private Date executedAt; // thời gian thực hiện
    private String content; // thời gian thực hiện
}
