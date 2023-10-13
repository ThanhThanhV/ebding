package com.xdp.event;

import com.esotericsoftware.minlog.Log;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.service.BiddingPackageService;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.HashMap;

@EnableAsync
@Configuration
@Log4j2
public class AsyncChangeExtensionListener {
    private ApplicationEventPublisher applicationEventPublisher;

    public AsyncChangeExtensionListener(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Async
    @EventListener
    public void handleChangeStateExtension(AsyncChangeExtensionLetterEvent event) throws Exception {
        System.out.println("AsyncChangeExtensionLetterEvent Listener : " + event.getClass().getSimpleName());
        try {
            HashMap<String, String> cmd = MapperUtils.map(event.data, HashMap.class);
            StaticContextAccessor.getBean(BiddingPackageService.class).changeStateExtensionLetter(event.companyId,
                    cmd.get("biddingPackageCode"));
        } catch (Exception ex) {
            Log.error(ex.getMessage());
        }
    }
}

