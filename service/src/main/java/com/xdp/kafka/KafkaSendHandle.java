package com.xdp.kafka;

import com.xdp.kafka.dto.EventRequest;
import com.xdp.kafka.service.EventPublish;
import com.xdp.lib.utils.StaticContextAccessor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Log4j2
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
