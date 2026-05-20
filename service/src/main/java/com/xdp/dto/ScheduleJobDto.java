package com.xdp.dto;

import lombok.*;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ScheduleJobDto {
    @NotNull
    private Instant dateSchedule;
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
