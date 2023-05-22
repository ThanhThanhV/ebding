package com.xdp.event;

import com.xdp.event.AsyncTestEvent;
import com.xdp.extern.EofficeService;
import com.xdp.lib.utils.StaticContextAccessor;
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
        // down
        //StaticContextAccessor.getBean(EofficeService.class).postDownLoad()
    }

    @Async
    @EventListener
    public void handleEOffice(AsyncHandleEOEvent event) throws Exception {
        System.out.println("AsyncCommonEvent Listener : " + event.getClass().getSimpleName());
    }
}
