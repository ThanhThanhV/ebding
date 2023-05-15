package com.xdp.event;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@Configuration
public class AsyncTestListener {
    @Async
    @EventListener
    public void listener1(AsyncTestEvent event) throws Exception {
        System.out.println("Listener1      : begin");
        Thread.sleep(5000);
        System.out.println("Listener1      : completed");
    }

    @Async
    @EventListener
    public void listener2(AsyncTestEvent event) throws Exception {
        System.out.println("Listener2      : begin");
        Thread.sleep(10000);
        System.out.println("Listener2      : completed");
    }
}
