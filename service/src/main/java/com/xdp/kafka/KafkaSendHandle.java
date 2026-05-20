package com.xdp.kafka;

import com.xdp.kafka.dto.EventRequest;
import com.xdp.kafka.service.EventPublish;
import com.xdp.lib.utils.StaticContextAccessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class KafkaSendHandle {

    public Object send(Long cid, String event,Object payload, String topic) {
        EventRequest<Object> request = new EventRequest<>();
        request.setEvent(event);
        request.setPayload(payload);
        request.setCompanyId(cid);

        StaticContextAccessor.getBean(EventPublish.class).publish(topic, request.getCompanyId(), request);
        return payload;
    }
}
