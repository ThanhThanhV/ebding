package com.xdp.service;


import com.xdp.dto.ProcurementPlanDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.ProcurementPlan;
import com.xdp.model.ProcurementPlanItem;
import com.xdp.repository.ProcurementPlanItemRepository;
import com.xdp.repository.ProcurementPlanRepository;
import com.xdp.workflow.sdk.service.WorkflowService;
import lombok.AllArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
public class ProcurementPlanService {

    private final ProcurementPlanRepository procurementPlanRepository;

    private final ProcurementPlanItemRepository procurementPlanItemRepository;

    private final WorkflowService workflowService;


    public ProcurementPlanDto createProcurementPlan(ProcurementPlanDto payload, String userId, Long companyId) throws Exception {

        boolean exists = procurementPlanRepository.existsByPlanCodeAndCompanyId(payload.getProcurementPlan().getPlanCode(), companyId);

        if (exists) {
            throw new Exception("Procurement Plan Code already exists");
        }

        ProcurementPlan procurementPlan = payload.getProcurementPlan();
        procurementPlan.setStatus(Constants.ENTITY_ACTIVE);
        procurementPlan.setCreateBy(userId);
        procurementPlan.setCompanyId(companyId);
        procurementPlan.setUpdateBy(userId);
        ProcurementPlan entity = procurementPlanRepository.save(procurementPlan);

        List<ProcurementPlanItem> listProcurementPlanItem = payload.getListProcurementPlanItem();
        listProcurementPlanItem.forEach(item -> {
            item.setProcurementPlanId(entity.getId());
                item.setCompanyId(companyId);
                item.setCreateBy(userId);
        });

        procurementPlanItemRepository.saveAll(listProcurementPlanItem);
//        NegotiationContractReport ncr = (NegotiationContractReport) workflowService.startRequest(procurementPlan, companyId, userId, ProcurementPlan.class.getSimpleName(), "eprocure_contract_negotiation", ProcurementPlan.getBiddingName(), "vi");


        return procurementPlan.toDto(procurementPlan,listProcurementPlanItem);
    }

    public ProcurementPlanDto getDetail(Long id, Long companyId) {
        ProcurementPlan entity = procurementPlanRepository.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        List<ProcurementPlanItem> listProcurementPlanItem = procurementPlanItemRepository.findAllByProcurementPlanIdAndCompanyId(entity.getId(), companyId);


        return entity.toDto(entity,listProcurementPlanItem);
        }



    public ProcurementPlanDto updateProcurementPlan(ProcurementPlanDto payload, String userId, Long companyId) {
        var procurementPlan = procurementPlanRepository.findById(payload.getProcurementPlan().getId()).orElseThrow(
                () -> new RuntimeException("ProcurementPlan Request not found with id: " + payload.getProcurementPlan().getId())
        );
        MapperUtils.mapIgnoreNull(payload.getProcurementPlan(), procurementPlan);
        procurementPlan.setUpdateBy(userId);

        procurementPlanRepository.save(procurementPlan);

//        MapperUtils.mapIgnoreNull(payload.getProcurementPlan(), exist);
        procurementPlan.setUpdateBy(userId);

        revokeItem(procurementPlan.getId(), companyId);

        List<ProcurementPlanItem> listProcurementPlanItem = payload.getListProcurementPlanItem();
        listProcurementPlanItem.forEach(item -> item.setProcurementPlanId(procurementPlan.getId()));

        List<ProcurementPlanItem> newlistProcurementPlanItem = procurementPlanItemRepository.saveAll(listProcurementPlanItem);

        procurementPlanRepository.save(procurementPlan);

        ProcurementPlanDto response = new ProcurementPlanDto();
        response.setProcurementPlan(procurementPlan);
        response.setListProcurementPlanItem(listProcurementPlanItem);

        return procurementPlan.toDto(procurementPlan,newlistProcurementPlanItem);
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

    public Page<ProcurementPlan> customFilter(List<Integer> status, List<Long> departmentId, List<Long> fundingSourceId, Integer year ,String planCode, Pageable pageable, Long companyId) {
        if(status.isEmpty() || status==null){
            status=null;
        }
        if(departmentId.isEmpty() || departmentId==null){
            departmentId=null;
        }
        if(fundingSourceId.isEmpty() || fundingSourceId==null){
            fundingSourceId=null;
        }

        if(planCode.isEmpty() || planCode.isBlank()){
            planCode=null;
        }

        return procurementPlanRepository.customFilter(status,departmentId,fundingSourceId, year, companyId, planCode, pageable);
    }




}
