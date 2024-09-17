package com.xdp.service;

import com.xdp.dto.ProcurementPlanDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.ProcurementPlan;
import com.xdp.model.ProcurementPlanItem;
import com.xdp.repository.ProcurementPlanItemRepository;
import com.xdp.repository.ProcurementPlanRepository;
import lombok.AllArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ProcurementPlanService {

    private ProcurementPlanRepository procurementPlanRepository;

    private ProcurementPlanItemRepository procurementPlanItemRepository;

    public ProcurementPlanDto createProcurementPlan(ProcurementPlanDto payload, String userId, Long companyId) throws Exception {

        boolean exists = procurementPlanRepository.existsByPlanCodeAndCompanyId(payload.getPlanCode(), companyId);

        if (exists) {
            throw new Exception("Procurement Plan Code already exists");
        }

        ProcurementPlan procurementPlan = MapperUtils.map(payload, ProcurementPlan.class);
        procurementPlan.setStatus(Constants.ENTITY_ACTIVE);
        procurementPlan.setCreateBy(userId);
        procurementPlan.setCompanyId(companyId);
        procurementPlan.setCreateDate(new Date());
        ProcurementPlan entity = procurementPlanRepository.save(procurementPlan);

        List<ProcurementPlanItem> listProcurementPlanItem = payload.getListProcurementPlanItem();
        listProcurementPlanItem.forEach(item -> item.setProcurementPlanId(entity.getId()));

        procurementPlanItemRepository.saveAll(listProcurementPlanItem);

        ProcurementPlanDto response = MapperUtils.map(entity, ProcurementPlanDto.class);
        response.setListProcurementPlanItem(listProcurementPlanItem);

        return response;
    }

    public ProcurementPlanDto findById(Long id, Long companyId) {
        ProcurementPlan entity = procurementPlanRepository.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        List<ProcurementPlanItem> listProcurementPlanItem = procurementPlanItemRepository.findAllByProcurementPlanId(entity.getId());

        ProcurementPlanDto response = MapperUtils.map(entity, ProcurementPlanDto.class);
        response.setListProcurementPlanItem(listProcurementPlanItem);

        return response;
        }



    public ProcurementPlanDto updateProcurementPlan(String id, ProcurementPlanDto payload, String userId) {
        ProcurementPlan exist = procurementPlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        MapperUtils.mapIgnoreNull(payload, ProcurementPlan.class);
        exist.setUpdateBy(userId);
        exist.setModifiedDate(new Date());

        revokeItem(exist.getId());

        List<ProcurementPlanItem> listProcurementPlanItem = payload.getListProcurementPlanItem();
        listProcurementPlanItem.forEach(item -> item.setProcurementPlanId(exist.getId()));

        procurementPlanItemRepository.saveAll(listProcurementPlanItem);

        procurementPlanRepository.save(exist);

        ProcurementPlanDto response = MapperUtils.map(exist, ProcurementPlanDto.class);
        response.setListProcurementPlanItem(listProcurementPlanItem);

        return response;
    }

    public void revokeItem(Long procurementPlanId){
        List<ProcurementPlanItem> procurementPlanItemList = procurementPlanItemRepository.findAllByProcurementPlanId(procurementPlanId);
        procurementPlanItemRepository.deleteAll(procurementPlanItemList);
    }


    public ProcurementPlan updateStatus(String id, Integer status, String userId) {
        ProcurementPlan procurementPlan = procurementPlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        procurementPlan.setStatus(status);
        procurementPlan.setUpdateBy(userId);
        procurementPlan.setModifiedDate(new Date());

        return procurementPlanRepository.save(procurementPlan);
    }

    public Page<ProcurementPlan> filter(
            ProcurementPlanDto procurementPlanDto,
            Pageable pageable) {

        return procurementPlanRepository.customFilter(
                procurementPlanDto.getPlanCode(),
                procurementPlanDto.getPlanName(),
                procurementPlanDto.getYear(),
//                estimatedAmountMin, estimatedAmountMax,
                procurementPlanDto.getFundingSourceId(),
                procurementPlanDto.getResponsibleUnitId(),
//                createDateStart, createDateEnd,
//                updateDateStart, updateDateEnd, status,
                pageable);
    }

    public Page<ProcurementPlanDto> getAll(Pageable pageable) {
        Page<ProcurementPlan> page = procurementPlanRepository.findAll(pageable);
        return page.map(entity -> MapperUtils.map(entity, ProcurementPlanDto.class));
    }

}
