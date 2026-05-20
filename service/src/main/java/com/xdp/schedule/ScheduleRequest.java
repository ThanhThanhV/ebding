package com.xdp.schedule;


import com.xdp.dto.ScheduleJobDto;
import com.xdp.kafka.dto.EventRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Kế thừa lớp sự kiện
 */

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleRequest extends EventRequest<ScheduleTaskCommand> {
    String id;
    String cmd;
    String channel;
    Instant executeTime;
}
