package com.xdp.schedule;

import com.xdp.kafka.dto.EventRequest;
import com.xdp.kafka.service.EventPublish;
import com.xdp.lib.utils.StaticContextAccessor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Lớp đẩy thông tin đến service schedule
 */

@Service
@RequiredArgsConstructor
public class EventV2Factory {
    private final String SCHEDULE_TOPIC = "schedule_request";

    public void publishSchedule(Long cid, EventRequest message) {
        publish(SCHEDULE_TOPIC, cid,message);
    }

    public void publish(String topic,Long cid, EventRequest message) {
        StaticContextAccessor.getBean(EventPublish.class).publish(topic,cid, message);
    }
}
