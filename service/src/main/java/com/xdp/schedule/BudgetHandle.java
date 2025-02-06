package com.xdp.schedule;

import com.xdp.kafka.KafkaDisruptor;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.kafka.handler.AbstractHandler;
import com.xdp.kafka.handler.HandlerFactory;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.service.SystemConfigService;
import jakarta.annotation.PostConstruct;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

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

    public BudgetHandle(BudgetSyncDataRepository budgetSyncDataRepository, BudgetRepository budgetRepository, SystemConfigService systemConfigService, HistorySyncDataRepository historySyncDataRepository, ProcurementPlanRepository procurementPlanRepository) {
        this.budgetSyncDataRepository = budgetSyncDataRepository;
        this.budgetRepository = budgetRepository;
        this.systemConfigService = systemConfigService;
        this.historySyncDataRepository = historySyncDataRepository;
        this.procurementPlanRepository = procurementPlanRepository;
    }

    @Override
    public String getType() {
        return eventType;
    }

    @Autowired
    private final BudgetSyncDataRepository budgetSyncDataRepository;
    @Autowired
    private final BudgetRepository budgetRepository;
    @Autowired
    private final SystemConfigService systemConfigService;
    @Autowired
    private final HistorySyncDataRepository historySyncDataRepository;
    @Autowired
    private final ProcurementPlanRepository procurementPlanRepository;

    @Override
    public Object process(EventRequest<Map<String, Object>> request) {
        try {
            Map<String, Object> payload = request.getPayload();
            processSaveRawData(payload);
            processHandleData();

            Map<String, String> messsage = new HashMap<>();
            messsage.put("Request data:  ", request.toString());
            checkLogError(messsage.toString(), "success");
        } catch (Exception ex) {
            if (request.getPayload() != null) {
                checkLogError(request.toString(), ex.toString());
            } else {
                checkLogError("not data", "not data");
            }
            log.error(ex);
        }
        return null;
    }

    @PostConstruct
    public void load() {
        HandlerFactory handlerFactory = new HandlerFactory();
        handlerFactory.addHandlers(new BudgetHandle(budgetSyncDataRepository, budgetRepository, systemConfigService, historySyncDataRepository, procurementPlanRepository));
        KafkaDisruptor.build(topic, bootstrapServers, group, handlerFactory);
    }

    public void processSaveRawData(Map<String, Object> mapper) {
        try {
            // Lấy dữ liệu từ mapper
            List<Map<String, String>> data = (List<Map<String, String>>) mapper.get("data");
            String getCompanyId = (String) mapper.get("companyId");
            Long companyId = Long.valueOf(getCompanyId);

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
                syncData.setCompanyId(companyId);
                budgetSyncDataList.add(syncData);
            }
            budgetSyncDataRepository.saveAll(budgetSyncDataList);
            Map<String, String> messsage = new HashMap<>();
            messsage.put("Data size", budgetSyncDataList.size() + "");
            checkLogError(messsage.toString(), "success");
        } catch (Exception e) {
            checkLogError(mapper.toString(), e.toString());
            log.error("Error processing raw data: ", e);
        }
    }

    public void checkLogError(String data, String error) {
        var dataProcess = new HistorySyncData();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcess.setTopicName(topic);
        dataProcess.setGroupName(group);
        historySyncDataRepository.save(dataProcess);
    }

    public void processHandleData() {
        try {
            // Lấy danh sách các bản ghi chưa được xử lý
            List<BudgetSyncData> budgetSyncDataList = budgetSyncDataRepository.findAllByIsProcessed(false);

            if (budgetSyncDataList != null && !budgetSyncDataList.isEmpty()) {
                // Lay cid tu system config
//                Long cidConfig = systemConfigService.getSystemConfig(0L, null);

                // Lấy tất cả các bản ghi Budget
                List<Budget> existingBudgetsList = budgetRepository.findAll();

                Map<String, Budget> existingBudgets = existingBudgetsList.stream()
                        .collect(Collectors.toMap(
                                budget -> budget.getBudgetCode() + "|" + budget.getVendorCode() + "|" +
                                        budget.getTransactionTime() + "|" + budget.getCurrentcyCode() + "|" + budget.getVersionCode(),
                                budget -> budget
                        ));

                // Danh sách để lưu cập nhật hoặc tạo mới
                List<Budget> budgetsToSave = new ArrayList<>();

                // Lặp qua danh sách BudgetSyncData để xử lý

                for (BudgetSyncData syncData : budgetSyncDataList) {
                    String key = syncData.getAccountCode() + "|" + syncData.getLevelCode() + "|" +
                            syncData.getTimeCode() + "|" + syncData.getUnit() + "|" + syncData.getVersionCode();

                    if (existingBudgets.containsKey(key)) {
                        // Nếu đã tồn tại, cập nhật giá trị mới
                        Budget existingBudget = existingBudgets.get(key);
                        existingBudget.setValue(syncData.getValue());
                        existingBudget.setCompanyId(syncData.getCompanyId());
                        budgetsToSave.add(existingBudget);
                    } else {
                        // Nếu chưa tồn tại, tạo mới và lưu vào bảng Budget
                        Budget newBudget = new Budget();
                        newBudget.setCompanyId(syncData.getCompanyId());
                        newBudget.setBudgetCode(syncData.getAccountCode());
                        newBudget.setVendorCode(syncData.getLevelCode());
                        newBudget.setTransactionTime(syncData.getTimeCode());
                        newBudget.setCurrentcyCode(syncData.getUnit());
                        newBudget.setVersionCode(syncData.getVersionCode());
                        newBudget.setValue(syncData.getValue());
                        newBudget.setCompanyId(syncData.getCompanyId());
                        budgetsToSave.add(newBudget);
                    }

                    // Đánh dấu bản ghi trong BudgetSyncData là đã xử lý
                    syncData.setIsProcessed(true);
                }

                // Lưu tất cả các Budget đã cập nhật hoặc tạo mới
                List<Budget> budgetList = budgetRepository.saveAll(budgetsToSave);

                // Lưu tất cả các BudgetSyncData đã đánh dấu là xử lý
                budgetSyncDataRepository.saveAll(budgetSyncDataList);
                Set<String> existingPlans = new HashSet<>();

                List<ProcurementPlan> procurementPlanListMap = new ArrayList<>();
                for (Budget budget : budgetList) {
                    String transactionTime = budget.getTransactionTime();

                    // Bỏ qua nếu transactionTime không hợp lệ (phải có ít nhất 4 ký tự)
                    if ((transactionTime != null || transactionTime.equalsIgnoreCase("")) && transactionTime.length() == 4) {
                        ProcurementPlan procurementPlan = new ProcurementPlan();
                        procurementPlan.setPlanCode(budget.getBudgetCode());
                        procurementPlan.setCompanyId(budget.getCompanyId());
                        procurementPlan.setYear(Integer.parseInt(transactionTime.substring(0, 4)));
                        procurementPlan.setPpState("APPROVED");
                        procurementPlan.setDepartmentCode(budget.getVendorCode());

                        // Kiểm tra trùng lặp bằng HashSet (tối ưu hơn vòng lặp lồng nhau)
                        String uniqueKey = procurementPlan.getDepartmentCode() + "-" + procurementPlan.getYear();
                        if (existingPlans.add(uniqueKey)) {
                            procurementPlanListMap.add(procurementPlan);
                        }
                    }
                }

                procurementPlanRepository.saveAll(procurementPlanListMap);
            }
        } catch (Exception e) {
            checkLogError(null, e.toString());
        }
    }
}
