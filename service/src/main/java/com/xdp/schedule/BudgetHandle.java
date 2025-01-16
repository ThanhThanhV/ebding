package com.xdp.schedule;

import com.xdp.kafka.KafkaDisruptor;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.kafka.handler.AbstractHandler;
import com.xdp.kafka.handler.HandlerFactory;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.BudgetSyncData;
import com.xdp.model.HistorySyncData;
import com.xdp.repository.BudgetSyncDataRepository;
import com.xdp.repository.HistorySyncDataRepository;
import jakarta.annotation.PostConstruct;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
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

    public BudgetHandle(BudgetSyncDataRepository budgetRepository, HistorySyncDataRepository historySyncDataRepository) {
        this.budgetRepository = budgetRepository;
        this.historySyncDataRepository = historySyncDataRepository;
    }

    @Override
    public String getType() {
        return eventType;
    }
    @Autowired
    private final BudgetSyncDataRepository budgetRepository;

    @Autowired
    private final HistorySyncDataRepository historySyncDataRepository;
    @Override
    public Object process(EventRequest<Map<String, Object>> request) {
        try {
            Map<String, Object> payload = request.getPayload();
            processSaveRawData(payload);

        } catch (Exception ex) {
            if(request.getPayload() != null){
                checkLogError(request.toString() , ex.toString());
            } else {
                checkLogError("not data" , "not data");
            }
            log.error(ex);
        }
        return null;
    }

    @PostConstruct
    public void load() {
        HandlerFactory handlerFactory = new HandlerFactory();
        handlerFactory.addHandlers(new BudgetHandle(budgetRepository, historySyncDataRepository));
        KafkaDisruptor.build(topic, bootstrapServers, group, handlerFactory);
    }

    public void processSaveRawData(Map<String, Object> mapper) {
        try {
            // Lấy dữ liệu từ mapper
            List<Map<String, String>> data = (List<Map<String, String>>) mapper.get("data");

            List<BudgetSyncData> budgetSyncDataList = new ArrayList<>();

            for (Map<String, String> entry : data) {
                BudgetSyncData syncData = new BudgetSyncData();
                syncData.setAccountCode(entry.getOrDefault("accountCode", ""));
                syncData.setLevelCode(entry.getOrDefault("levelCode", ""));
                syncData.setTimeCode(entry.getOrDefault("timeCode", ""));
                syncData.setUnit(entry.getOrDefault("unit", ""));
                syncData.setVersionCode(entry.getOrDefault("versionCode", ""));
                syncData.setValue(entry.getOrDefault("value", ""));
                syncData.setIsProcessed(false);
                budgetSyncDataList.add(syncData);
            }
            budgetRepository.saveAll(budgetSyncDataList);
            Map<String, String> messsage = new HashMap<>();
            messsage.put("Data size", budgetSyncDataList.size()+"");
            checkLogError(messsage.toString() , "success");
        } catch (Exception e) {
            checkLogError(mapper.toString() , e.toString());
            log.error("Error processing the data: ", e);
        }
    }

    public void checkLogError(String data , String error) {
        var dataProcess = new HistorySyncData();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcess.setTopic(topic);
        dataProcess.setGroup(group);
        historySyncDataRepository.save(dataProcess);
    }

}
