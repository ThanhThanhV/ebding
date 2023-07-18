package com.xdp.event;

import com.xdp.dto.StateHistoryCreateDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.service.*;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@Configuration
@Log4j2
public class AsyncStateListener {

    @Async
    @EventListener
    public void handleChangeState(AsyncChangeStateEvent event) throws Exception {
        System.out.println("AsyncChangeStateEvent Listener : " + event.getClass().getSimpleName());

        StateHistoryCreateDto dto = MapperUtils.map(event.data, StateHistoryCreateDto.class);
        StaticContextAccessor.getBean(StateHistoryService.class).updateOrCreate(event.companyId, "system",dto);
    }
}
