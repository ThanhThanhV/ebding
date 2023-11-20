package com.xdp.event;

import com.xdp.dto.StateHistoryDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.BiddingPackage;
import com.xdp.model.ExPersistableEntity;
import com.xdp.service.BiddingPackageService;
import com.xdp.service.HistoryService;
import com.xdp.service.StateHistoryService;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@Configuration
@Log4j2
public class AsyncAuditListener {
    private ApplicationEventPublisher applicationEventPublisher;

    public AsyncAuditListener(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Async
    @EventListener
    public void handleChangeState(AsyncAuditEvent event) throws Exception {
        System.out.println("AsyncAuditEvent Listener : " + event.getClass().getSimpleName());

        ExPersistableEntity entity = MapperUtils.map(event.data, ExPersistableEntity.class);

        StaticContextAccessor.getBean(HistoryService.class).auditLog(
                entity.getCompanyId(), entity.getUpdateBy(), event.eventKey, entity);
    }
}
