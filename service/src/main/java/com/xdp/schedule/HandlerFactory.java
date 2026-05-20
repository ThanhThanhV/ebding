package com.xdp.schedule;

import com.lmax.disruptor.EventHandler;
import com.xdp.kafka.disruptor.DisruptorEvent;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.lib.tenant.TenantManager;
import com.xdp.utils.enums.ScheduleEventEnum;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.Json;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Xử lý dữ liệu trong quá trình trao đổi sự kiên
 */

@Slf4j
@Service
public class HandlerFactory implements EventHandler<DisruptorEvent<String, byte[]>> {
    private static Map<String, Handler> mapper = new ConcurrentHashMap<>();

    @Autowired
    public HandlerFactory(TenantManager tenantManager, ApplicationEventPublisher applicationEventPublisher) {
//        mapper.put(ScheduleEventEnum.SCHEDULE_EVENT_MAIL.getValue(), new NotificationHandler(tenantManager));
        mapper.put(ScheduleEventEnum.SCHEDULE_EVENT_BIDDING_PACKAGE.getValue(), new BiddingPackageHandler(tenantManager, applicationEventPublisher));
        mapper.put(ScheduleEventEnum.SCHEDULE_EVENT_REMIND_CHECK_LIST.getValue(), new RemindJobHandler(tenantManager, applicationEventPublisher));
    }

    @Override
    public void onEvent(DisruptorEvent<String, byte[]> event, long sequence, boolean endOfBatch) {
        try {
            System.out.println("event:" + event);
            Buffer record = Buffer.buffer(event.getConsumerRecord().value());
            EventRequest<Map<String, Object>> eventRequest = Json.decodeValue(record, EventRequest.class);
            mapper.get(eventRequest.getEvent()).process(eventRequest.getPayload());
        } catch (Exception ex) {
            log.error(String.valueOf(ex));
        }
    }
}
