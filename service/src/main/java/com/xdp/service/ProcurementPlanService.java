package com.xdp.service;


import com.xdp.dto.ProcurementPlanDto;
import com.xdp.dto.ProcurementPlanSearchDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.DataProcessAutoCall;
import com.xdp.model.ProcurementPlan;
import com.xdp.model.ProcurementPlanItem;
import com.xdp.repository.DataProcessAutoCallRepo;
import com.xdp.repository.ProcurementPlanItemRepository;
import com.xdp.repository.ProcurementPlanRepository;
import com.xdp.utils.enums.ProcurementPlanStateEnum;
import com.xdp.workflow.sdk.service.WorkflowService;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class ProcurementPlanService {

    private final ProcurementPlanRepository procurementPlanRepository;

    private final ProcurementPlanItemRepository procurementPlanItemRepository;
    private final DataProcessAutoCallRepo dataProcessAutoCallRepo;

    private final WorkflowService workflowService;


    public ProcurementPlanDto createProcurementPlan(ProcurementPlanDto payload, String userId, Long companyId) throws Exception {

        boolean exists = procurementPlanRepository.existsByPlanCodeAndCompanyId(payload.getPlanCode(), companyId);
        if (exists) {
            throw new Exception("Mã kế hoạch mua sắm đã tồn tại: "+payload.getPlanCode());
        }
        var procurementPlan = new ProcurementPlan();
        procurementPlan = MapperUtils.map(payload, procurementPlan);
        procurementPlan.setStatus(Constants.ENTITY_ACTIVE);
        procurementPlan.setCreateBy(userId);
        procurementPlan.setCompanyId(companyId);
        procurementPlan.setUpdateBy(userId);
        procurementPlan.setPpState(ProcurementPlanStateEnum.NEW.getValue());
        var entity = procurementPlanRepository.save(procurementPlan);

        var listProcurementPlanItem = payload.getListProcurementPlanItem();
        listProcurementPlanItem.forEach(item -> {
            item.setProcurementPlanId(entity.getId());
            item.setCreateBy(userId);
            item.setUpdateBy(userId);
            item.setCompanyId(companyId);
            item.setStatus(Constants.ENTITY_ACTIVE);
        });

        var item = procurementPlanItemRepository.saveAll(listProcurementPlanItem);

        ProcurementPlan ncr = (ProcurementPlan) workflowService.startRequest(procurementPlan, companyId, userId, ProcurementPlan.class.getSimpleName(), "eprocure_purchase_planning", procurementPlan.getPlanName(), "vi");


        return procurementPlan.toDto(procurementPlan,item);
    }

    public ProcurementPlanDto getDetail(Long id, Long companyId) {
        ProcurementPlan entity = procurementPlanRepository.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        List<ProcurementPlanItem> listProcurementPlanItem = procurementPlanItemRepository.findAllByProcurementPlanId(entity.getId());


        return entity.toDto(entity,listProcurementPlanItem);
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
        listProcurementPlanItem.forEach(item -> {
            if(item.getId() == null) {
                item.setProcurementPlanId(procurementPlan.getId());
                item.setCreateBy(userId);
                item.setUpdateBy(userId);
                item.setCompanyId(companyId);
                item.setStatus(Constants.ENTITY_ACTIVE);
                listItemUpdate.add(item);
            } else {
                var prItem = procurementPlanItemRepository.findById(item.getId()).orElseThrow(
                        () -> new RuntimeException("Procurement Request Item not found with id: " + item.getId())
                );
                prItem.setProcurementPlanId(item.getProcurementPlanId());
                prItem.setItemTypeId(item.getItemTypeId());
                prItem.setTotal(item.getTotal());
                prItem.setTarget(item.getTarget());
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
        if(req.get("processInstanceId") == null){
            throw new BusinessException("ProcessInstanceId không tồn tại");
        }
        var pr = procurementPlanRepository.findByCompanyIdAndStatusAndProcessInstanceId(cid, Constants.ENTITY_ACTIVE, Long.parseLong(req.get("processInstanceId").toString())).orElse(new ProcurementPlan());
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




}
