package com.xdp.event;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class SpringContextHolder implements ApplicationContextAware {

    private static ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        SpringContextHolder.context = applicationContext;
    }

    public static void publishEvent(Object event) {
        context.publishEvent(event);
    }

    public static <T> T getBean(Class<T> clazz) {
        return context.getBean(clazz);
    }
}