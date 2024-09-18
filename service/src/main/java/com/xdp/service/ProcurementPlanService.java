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
import lombok.AllArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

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
            throw new Exception("Procurement Plan Code already exists");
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

        List<ProcurementPlanItem> listProcurementPlanItem = procurementPlanItemRepository.findAllByProcurementPlanIdAndCompanyId(entity.getId(), companyId);


        return entity.toDto(entity,listProcurementPlanItem);
        }



    public ProcurementPlanDto updateProcurementPlan(ProcurementPlanDto payload, String userId, Long companyId) {
        var procurementPlan = procurementPlanRepository.findById(payload.getId()).orElseThrow(
                () -> new RuntimeException("ProcurementPlan Request not found with id: " + payload.getId())
        );
        MapperUtils.mapIgnoreNull(payload , procurementPlan);
        procurementPlan.setUpdateBy(userId);

        procurementPlanRepository.save(procurementPlan);

        procurementPlan.setUpdateBy(userId);

        revokeItem(procurementPlan.getId(), companyId);

        List<ProcurementPlanItem> listProcurementPlanItem = payload.getListProcurementPlanItem();
        listProcurementPlanItem.forEach(item -> item.setProcurementPlanId(procurementPlan.getId()));

        var items = procurementPlanItemRepository.saveAll(listProcurementPlanItem);

        procurementPlanRepository.save(procurementPlan);

        return procurementPlan.toDto(procurementPlan,items);
    }


    public void revokeItem(Long procurementPlanId, Long companyId){
        List<ProcurementPlanItem> procurementPlanItemList = procurementPlanItemRepository.findAllByProcurementPlanIdAndCompanyId(procurementPlanId, companyId);
        procurementPlanItemRepository.deleteAll(procurementPlanItemList);
    }


    public ProcurementPlan delete(Long id, String userId, Long companyId) {
        ProcurementPlan procurementPlan = procurementPlanRepository.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        procurementPlan.setStatus(Constants.ENTITY_INACTIVE);
        procurementPlan.setUpdateBy(userId);
        procurementPlan.setModifiedDate(new Date());

        return procurementPlanRepository.save(procurementPlan);
    }

    public Page<ProcurementPlan> search(ProcurementPlanSearchDto searchDto, Long cid , Pageable pageable) {
        var status = !searchDto.getStatus().isEmpty() ? searchDto.getStatus() : null;
        var departmentId = !searchDto.getDepartmentId().isEmpty() ? searchDto.getDepartmentId() : null;
        var fundingSourceId = !searchDto.getFundingSourceId().isEmpty() ? searchDto.getFundingSourceId() : null;
        var year = searchDto.getYear() != null ? searchDto.getYear() : null;
//        var planCode = searchDto.getPlanCode() == null ? "#" : searchDto.getPlanCode();
        var search = searchDto.getSearch() == null ? "#" : searchDto.getSearch();

        return procurementPlanRepository.search(cid ,
                search ,
                status ,
                departmentId ,
                fundingSourceId ,
                year ,
                pageable
        );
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





}
