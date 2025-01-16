package com.xdp.event;

import com.xdp.dto.BudgetDto;
import com.xdp.kafka.KafkaDisruptor;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.kafka.handler.AbstractHandler;
import com.xdp.kafka.handler.HandlerFactory;
import com.xdp.repository.BudgetRepository;
import jakarta.annotation.PostConstruct;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Log4j2
@Service
public class BudgetHandle extends AbstractHandler<Map<String, Object>> {
    private String eventType = "sync-data";

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.group}")
    private String group;

    @Value("${nspace.budgetTopic}")
    private String topic;

    public BudgetHandle(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    @Override
    public String getType() {
        return eventType;
    }
    @Autowired
    private final BudgetRepository budgetRepository;

    @Override
    public Object process(EventRequest<Map<String, Object>> request) {
        try {
            Map<String, Object> payload = request.getPayload();
            process(payload);

        } catch (Exception ex) {
            log.error(ex);
        }
        return null;
    }

    @PostConstruct
    public void load() {
        HandlerFactory handlerFactory = new HandlerFactory();
        handlerFactory.addHandlers(new BudgetHandle(budgetRepository));
        KafkaDisruptor.build(topic, bootstrapServers, group, handlerFactory);
    }

    public void process(Map<String, Object> mapper) {
        try {
            // Lấy dữ liệu từ mapper
            List<Map<String, String>> data = (List<Map<String, String>>) mapper.get("data");

            List<BudgetDto> budgetDtoList = new ArrayList<>();

            for (Map<String, String> entry : data) {
                BudgetDto dto = new BudgetDto();
                dto.setAccountCode(entry.getOrDefault("account_code", ""));
                dto.setLevelCode(entry.getOrDefault("level_code", ""));
                dto.setTimeCode(entry.getOrDefault("time_code", ""));
                dto.setUnit(entry.getOrDefault("unit", ""));
                dto.setVersionCode(entry.getOrDefault("version_code", ""));
                dto.setValue(entry.getOrDefault("value", ""));
                budgetDtoList.add(dto);
            }

        } catch (Exception e) {
            log.error("Error processing the data: ", e);
        }
    }

}
