package com.xdp.service;


import com.xdp.dto.ProcurementPlanDto;
import com.xdp.dto.ProcurementPlanItemDto;
import com.xdp.dto.ProcurementPlanSearchDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.enums.ProcurementPlanStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import lombok.AllArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ProcurementPlanService {

    private final ProcurementPlanRepository procurementPlanRepository;

    private final ProcurementPlanItemRepository procurementPlanItemRepository;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final WorkflowService workflowService;
    private final BudgetRepository budgetRepository;

    public ProcurementPlanDto createProcurementPlan(ProcurementPlanDto payload, String userId, Long companyId) throws Exception {
        payload.setId(null);
        boolean exists = procurementPlanRepository.existsByPlanCodeAndCompanyId(payload.getPlanCode(), companyId);
        if (exists) {
            throw new Exception("Mã kế hoạch mua sắm đã tồn tại: "+payload.getPlanCode());
        }
        var procurementPlan = new ProcurementPlan();
        procurementPlan = MapperUtils.map(payload, procurementPlan);
        Integer count = procurementPlanRepository.countAllByCompanyIdAndStatus(companyId, 1);
        procurementPlan.setPlanCode("KH/" + (count + 1));
        procurementPlan.setStatus(Constants.ENTITY_ACTIVE);
        procurementPlan.setCreateBy(userId);
        procurementPlan.setCompanyId(companyId);
        procurementPlan.setUpdateBy(userId);
        procurementPlan.setPpState(ProcurementPlanStateEnum.NEW.getValue());
//        ProcurementPlan ncr = (ProcurementPlan) workflowService.startRequest(procurementPlan, companyId, userId, ProcurementPlan.class.getSimpleName(), null, "eprocure_purchase_planning_v2", procurementPlan.getPlanName(), "vi");

        var entity = procurementPlanRepository.save(procurementPlan);

        List<ProcurementPlanItem> listProcurementPlanItem = new ArrayList<>();
        var listProcurementPlanItemDto =  payload.getListProcurementPlanItem();
        for (ProcurementPlanItemDto itemDto: listProcurementPlanItemDto) {
            var item = new ProcurementPlanItem();
            item = MapperUtils.map(itemDto, item);
            item.setProcurementPlanId(entity.getId());
            item.setItemCatalog(PriceBank.ITEM_CATALOG_V2); // KHMS chọn hàng từ danh mục MD mới
            item.setCreateBy(userId);
            item.setUpdateBy(userId);
            item.setCompanyId(companyId);
            item.setStatus(Constants.ENTITY_ACTIVE);
            listProcurementPlanItem.add(item);
        }

        var ls = procurementPlanItemRepository.saveAll(listProcurementPlanItem);



        return procurementPlan.toDto(procurementPlan, ls.stream().map(o -> o.toDto(ProcurementPlanItemDto.class)).collect(Collectors.toList()), null);
    }

    public ProcurementPlanDto getDetail(Long id, Long companyId) {
        ProcurementPlan entity = procurementPlanRepository.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        List<ProcurementPlanItem> listProcurementPlanItem = procurementPlanItemRepository.findAllByProcurementPlanId(entity.getId());

        List<Budget> listBudget = budgetRepository.findAllByTransactionTimeContainingAndVendorCode(entity.getYear()+"", entity.getDepartmentCode());

        ProcurementPlanDto dto = entity.toDto(entity,listProcurementPlanItem.stream().map(o -> o.toDto(ProcurementPlanItemDto.class)).collect(Collectors.toList()), listBudget);
        dto.buildConfigWorkflow();
        return dto;
        }



    public String updateProcurementPlan(ProcurementPlanDto payload, String userId, Long companyId) {
        var procurementPlan = procurementPlanRepository.findById(payload.getId()).orElseThrow(
                () -> new RuntimeException("ProcurementPlan Request not found with id: " + payload.getId())
        );
        MapperUtils.mapIgnoreNull(payload , procurementPlan);
        procurementPlan.setUpdateBy(userId);

        procurementPlanRepository.save(procurementPlan);

        var listItemOld = procurementPlanItemRepository.findAllByProcurementPlanId(procurementPlan.getId());
        var listProcurementPlanItem = payload.getListProcurementPlanItem();

        //item xoa
        List<ProcurementPlanItem> listItemInactive = new ArrayList<>();
        listItemOld.forEach(item -> {
            var found = listProcurementPlanItem.stream()
                    .anyMatch(i -> i.getId() != null && i.getId().equals(item.getId()));

            if (!found) {
                item.setStatus(Constants.ENTITY_INACTIVE);
                listItemInactive.add(item);
            }
        });
        procurementPlanItemRepository.saveAll(listItemInactive);

        //update item moi
        List<ProcurementPlanItem> listItemUpdate = new ArrayList<>();
        listProcurementPlanItem.forEach(itemDto -> {
            var item = new ProcurementPlanItem();
            item = MapperUtils.map(itemDto, item);
            if(item.getId() == null) {
                item.setProcurementPlanId(procurementPlan.getId());
                item.setItemCatalog(PriceBank.ITEM_CATALOG_V2); // dòng mới chọn từ danh mục MD mới
                item.setCreateBy(userId);
                item.setUpdateBy(userId);
                item.setCompanyId(companyId);
                item.setStatus(Constants.ENTITY_ACTIVE);
                listItemUpdate.add(item);
            } else {
                var prItem = procurementPlanItemRepository.findById(item.getId()).orElseThrow(
                        () -> new RuntimeException("Procurement Request Item not found with id: " + itemDto.getId())
                );
                item.setItemTypeId(prItem.getItemTypeId());
                item.setItemGroupId(prItem.getItemGroupId());
                item.setDescription(prItem.getDescription());
                item.setItemLevelId(prItem.getItemLevelId());
                item.setQuantity(prItem.getQuantity());
                item.setQuantity2(prItem.getQuantity2());
                item.setQuantity3(prItem.getQuantity3());
                item.setItemGroupId(prItem.getItemGroupId());
                prItem.setUpdateBy(userId);
                listItemUpdate.add(prItem);
            }
        });

        procurementPlanItemRepository.saveAll(listItemUpdate);
        return "Success";

    }


    public String delete(Long id ) {
        var pr = procurementPlanRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Procurement Request not found with id: " + id)
        );
        pr.setStatus(Constants.ENTITY_INACTIVE);
        procurementPlanRepository.save(pr);

        var listItem = procurementPlanItemRepository.findAllByProcurementPlanId(id);
        listItem.forEach(item -> {
            item.setStatus(Constants.ENTITY_INACTIVE);
        });
        procurementPlanItemRepository.saveAll(listItem);

        return "Success";
    }


    public Page<ProcurementPlan> search(ProcurementPlanSearchDto searchDto, Long cid , Pageable pageable) {
        var departmentId = !searchDto.getDepartmentId().isEmpty() ? searchDto.getDepartmentId() : null;
        var fundingSourceId = !searchDto.getFundingSourceId().isEmpty() ? searchDto.getFundingSourceId() : null;
        var year = searchDto.getYear() != null ? searchDto.getYear() : null;
//        var planCode = searchDto.getPlanCode() == null ? "#" : searchDto.getPlanCode();
        var search = searchDto.getSearch() == null ? "#" : searchDto.getSearch();
        var ppState = !searchDto.getPpState().isEmpty() ? searchDto.getPpState() : null;
        List<Budget> budgetList = budgetRepository.findAll();
        List<ProcurementPlan> procurementPlanListMap = new ArrayList<>();
        for(Budget budget : budgetList){
            ProcurementPlan procurementPlan = new ProcurementPlan();
            if (budget.getTransactionTime() != null && budget.getTransactionTime().length() >= 6) {
                String planCode = budget.getBudgetCode() + "." + budget.getTransactionTime().substring(4, 6);
                procurementPlan.setPlanCode(planCode);
            } else {
                // Xử lý khi transactionTime không hợp lệ
                procurementPlan.setPlanCode(budget.getBudgetCode()); // Hoặc giá trị mặc định
            }
            procurementPlan.setYear(Integer.parseInt(budget.getTransactionTime().substring(0, 4)));
            String value = budget.getValue();

            BigDecimal amount = (value == null || value.trim().isEmpty()) ? BigDecimal.ZERO : new BigDecimal(value);
            procurementPlan.setEstimatedAmount(amount);


//            procurementPlan.set
        }
        return procurementPlanRepository.search(cid ,
                search ,
                departmentId ,
                fundingSourceId ,
                ppState,
                year ,
                pageable
        );
    }

    public void syncCancel( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , com.xdp.utils.constant.Constants.CANCELED , req); // 3 phê duyệt
    }

    public void syncWaiting( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.PENDING.getValue() , req); // 2 chờ phê duyệt
    }

    public void syncReject( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.REJECT.getValue(), req); // từ chối
    }

    public void syncApprove( Long cid , String uid , Map<String , Object> req) {
        syncStage(cid , uid , ProcurementPlanStateEnum.APPROVED.getValue() , req); // 3 phê duyệt
    }

    public void syncStage(Long cid , String uid , String stage , Map<String , Object> req) {
        if(req.get("rootId") == null){
            throw new BusinessException("RootId không tồn tại");
        }
        var pr = procurementPlanRepository.findByCompanyIdAndStatusAndId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("rootId").toString())).orElse(new ProcurementPlan());
        if(pr.isNew()){
            throw new BusinessException("Không tìm thấy yêu cầu");
        }
        pr.setPpState(stage);
        procurementPlanRepository.save(pr);
    }

    public void checkLogError(String data , String error) {
        var dataProcess = new DataProcessAutoCall();
        dataProcess.setData(data);
        dataProcess.setError(error);
        dataProcessAutoCallRepo.save(dataProcess);
    }

    public List<ProcurementPlan> getAll(Long cid) {
        return procurementPlanRepository.findAllByCompanyIdAndStatus(cid , Constants.ENTITY_ACTIVE);
    }

    private final BudgetSyncDataRepository budgetSyncDataRepository;
    private final SystemConfigService systemConfigService;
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
                                budget -> budget,
                                (existing, duplicate) -> existing // Giữ bản ghi đầu tiên, bỏ bản ghi trùng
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
