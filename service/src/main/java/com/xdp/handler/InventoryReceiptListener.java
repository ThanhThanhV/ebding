package com.xdp.handler;

import com.xdp.kafka.KafkaDisruptor;
import com.xdp.kafka.handler.HandlerFactory;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Đăng ký nhận sự kiện phiếu nhập kho được duyệt từ scm-inv (giá nhập kho cho ngân hàng giá). */
@Service
@Slf4j
@RequiredArgsConstructor
public class InventoryReceiptListener {

    private final InventoryReceiptApprovedHandler handler;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.group:ebidding-service}")
    private String group;

    /** Phải trùng nspace.price-bank.inventory-receipt-topic bên scm-inv. */
    @Value("${nspace.price-bank.inventory-receipt-topic:scm-inv-inventory-receipt-approved}")
    private String topic;

    @PostConstruct
    public void load() {
        try {
            HandlerFactory factory = new HandlerFactory();
            factory.addHandlers(handler);
            KafkaDisruptor.build(topic, bootstrapServers, group, factory);
            log.info("Ngân hàng giá: nghe sự kiện nhập kho trên topic {} (group {})", topic, group);
        } catch (Exception e) {
            log.error("Ngân hàng giá: không đăng ký được topic {}: {}", topic, e.getMessage(), e);
        }
    }
}
