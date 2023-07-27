package com.xdp.event;

import com.xdp.dto.StateHistoryDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.model.BiddingPackage;
import com.xdp.service.*;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@Configuration
@Log4j2
public class AsyncStateListener {
    private ApplicationEventPublisher applicationEventPublisher;

    public AsyncStateListener(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Async
    @EventListener
    public void handleChangeState(AsyncChangeStateEvent event) throws Exception {
        System.out.println("AsyncChangeStateEvent Listener : " + event.getClass().getSimpleName());

        StateHistoryDto dto = MapperUtils.map(event.data, StateHistoryDto.class);
        StaticContextAccessor.getBean(StateHistoryService.class).updateOrCreate(event.companyId, "system", dto);

        // push event for change state
        applicationEventPublisher.publishEvent(new AsyncAfterChangeStateEvent(this, event.companyId, 0, dto.getRefType(), dto));
    }

    @Async
    @EventListener
    public void handleAfterChangeState(AsyncAfterChangeStateEvent event) throws Exception {
        System.out.println("AsyncAfterChangeStateEvent Listener : " + event.getClass().getSimpleName());
        StateHistoryDto dto = MapperUtils.map(event.data, StateHistoryDto.class);

        if (event.eventKey.equals(BiddingPackage.class.getSimpleName())) {
            StaticContextAccessor.getBean(BiddingPackageService.class).handleChangeState(
                    event.companyId, dto.getRefId(), dto.getState());
        }
    }
}
