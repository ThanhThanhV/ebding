package com.xdp.kafka;

import com.xdp.kafka.dto.EventRequest;
import com.xdp.kafka.handler.AbstractHandler;
import com.xdp.model.HistorySyncData;
import com.xdp.repository.HistorySyncDataRepository;
import com.xdp.repository.ProcurementPlanRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class ProcurementPlanHandle extends AbstractHandler<Map<String, Object>> {

    private String eventType = "sync-procurement-request-data";

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.group}")
    private String group;

    @Value("${spring.kafka.topic.procurement-request-topic:procurement-request-topic}")
    private String topic;

    @Autowired
    private final ProcurementPlanRepository procurementPlanRepository;
    @Autowired
    private final HistorySyncDataRepository historySyncDataRepository;
    public ProcurementPlanHandle(ProcurementPlanRepository procurementPlanRepository, HistorySyncDataRepository historySyncDataRepository) {
        this.procurementPlanRepository = procurementPlanRepository;
        this.historySyncDataRepository = historySyncDataRepository;
    }

    @Override
    public String getType() {
        return null;
    }

    @Override
    public Object process(EventRequest<Map<String, Object>> request) {
        try {
            Map<String, String> messsage = new HashMap<>();
            messsage.put("Request data:  ", request.toString());
            checkLogError(messsage.toString(), "data received");

            Map<String, Object> payload = request.getPayload();
//            processSaveRawData(payload);
//            processHandleData();

        } catch (Exception ex) {
            if (request.getPayload() != null) {
                checkLogError(request.toString(), ex.toString());
            } else {
                checkLogError("not data", "not data");
            }
            log.error(String.valueOf(ex));
        }
        return null;
    }

    public void checkLogError(String data, String error) {
        var dataProcess = new HistorySyncData();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcess.setTopicName("procurement-request-topic");
        dataProcess.setGroupName("ebidding-group-v2");
        historySyncDataRepository.save(dataProcess);
    }
}
