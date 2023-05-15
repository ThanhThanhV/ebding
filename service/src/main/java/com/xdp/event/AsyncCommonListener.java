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
    public void listener1(AsyncCommonEvent event) throws Exception {
        System.out.println("AsyncCommonEvent Listener1      : begin");
        Thread.sleep(5000);
//        System.out.println("Listener1 ===> eventKey=" + event.getEventKey());
        System.out.println("AsyncCommonEvent Listener1      : completed");
    }

    @Async
    @EventListener
    public void listener2(AsyncCommonEvent event) throws Exception {
        System.out.println("AsyncCommonEvent Listener2      : begin");
        Thread.sleep(10000);
        System.out.println("AsyncCommonEvent Listener2      : completed");
    }
}
