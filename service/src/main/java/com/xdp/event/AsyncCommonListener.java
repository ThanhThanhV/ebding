package com.xdp.event;

import com.xdp.event.AsyncTestEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@Configuration
public class AsyncCommonListener {
    @Async
    @EventListener
    public void downFileFromEO(AsyncDownFileFromEOEvent event) throws Exception {
        System.out.println("AsyncCommonEvent Listener : " + event.getClass().getSimpleName());
    }

    @Async
    @EventListener
    public void handleEOffice(AsyncHandleEOEvent event) throws Exception {
        System.out.println("AsyncCommonEvent Listener : " + event.getClass().getSimpleName());
    }
}
