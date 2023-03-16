package com.xdp.schedule;


import com.xdp.dto.ScheduleJobDto;
import com.xdp.kafka.dto.EventRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Kế thừa lớp sự kiện
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleRequestBidding extends EventRequest<ScheduleJobDto> {
    String id;
    String cmd;
    String channel;
    Date executeTime;
}
