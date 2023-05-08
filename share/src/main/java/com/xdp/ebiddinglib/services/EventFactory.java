package com.xdp.ebiddinglib.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.kafka.service.EventPublish;
import com.xdp.lib.utils.StaticContextAccessor;

/**
 * Lớp đẩy thông tin đến service schedule
 */

@Service
@RequiredArgsConstructor
public class EventFactory {
    private final String NOTICE_TOPIC = "notice";

    public void publishNotice(Long cid, EventRequest message) {
        publish(NOTICE_TOPIC, cid, message);
    }

    public void publish(String topic,Long cid, EventRequest message) {
        StaticContextAccessor.getBean(EventPublish.class).publish(topic, cid, message);
    }
}

