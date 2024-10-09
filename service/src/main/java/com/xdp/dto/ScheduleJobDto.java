package com.xdp.dto;

import lombok.*;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.util.Date;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ScheduleJobDto {
    @NotNull
    private Date dateSchedule;
    @NotNull
    private String transactionId;
    @NotNull
    private Long companyId;
    @NotNull
    private String event;
    @NotNull
    private String requesterId;
    @NotNull
    private String action;
    @NotNull
    private String cmd;
    private String objectId;
    private Object payload;
}
