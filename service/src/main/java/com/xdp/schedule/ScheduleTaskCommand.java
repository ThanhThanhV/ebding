package com.xdp.schedule;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Đối tượng trao đổi trong các sự kiên
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ScheduleTaskCommand {
    private Long companyId;
    private Long taskId; // emailSentId
    private String event;
    private String action;
    private Long actionId;
    private String candidates;
    private Instant executeTime;
}
