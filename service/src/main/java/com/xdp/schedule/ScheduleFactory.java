package com.xdp.schedule;

import com.lmax.disruptor.EventHandler;
//import com.xdp.crm.sale.notice.ContractNoticeService;
import com.xdp.kafka.KafkaDisruptor;
import com.xdp.lib.tenant.TenantManager;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp cấu hình để lắng nghe sự kiện trả về
 */

@Service
@RequiredArgsConstructor
public class ScheduleFactory {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;
    @Value("${spring.kafka.group:eprocure}")
    private String group; // khai báo nhóm nhận

    @Value("${nspace.scheduleTopic:ebidding-bsr-service}")
    public String scheduleTopic; // khai báo kênh nhận

    @Autowired
    protected TenantManager tenantManager;

    @Autowired
    protected ApplicationEventPublisher applicationEventPublisher;

    // nhận tất cả các sự kiện trả về
    @PostConstruct
    public void load() {
        List<EventHandler> handlers = new ArrayList<>();
        // add handler to listen
        handlers.add(new HandlerFactory(tenantManager, applicationEventPublisher));
        // topic handler = bidding_package : cần giống bên Channel khi truyên đi
        KafkaDisruptor.build(scheduleTopic, bootstrapServers, group, handlers.toArray(EventHandler[]::new));
    }
}
