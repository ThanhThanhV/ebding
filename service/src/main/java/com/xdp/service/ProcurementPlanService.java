package com.xdp.service;


import com.xdp.dto.ProcurementPlanDto;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.ProcurementPlan;
import com.xdp.model.ProcurementPlanItem;
import com.xdp.repository.ProcurementPlanItemRepository;
import com.xdp.repository.ProcurementPlanRepository;
import lombok.AllArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
public class ProcurementPlanService {

    private final ProcurementPlanRepository procurementPlanRepository;

    private final ProcurementPlanItemRepository procurementPlanItemRepository;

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

        return procurementPlan.toDto(procurementPlan,listProcurementPlanItem);
    }

    public ProcurementPlanDto getDetail(Long id, Long companyId) {
        ProcurementPlan entity = procurementPlanRepository.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        List<ProcurementPlanItem> listProcurementPlanItem = procurementPlanItemRepository.findAllByProcurementPlanIdAndCompanyId(entity.getId(), companyId);


        return entity.toDto(entity,listProcurementPlanItem);
        }



    public ProcurementPlanDto updateProcurementPlan(Long id, ProcurementPlanDto payload, String userId, Long companyId) {
        ProcurementPlan exist = procurementPlanRepository.findByIdAndCompanyId(id,companyId)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        MapperUtils.mapIgnoreNull(payload.getProcurementPlan(), exist);
        exist.setUpdateBy(userId);

        revokeItem(exist.getId(), companyId);

        List<ProcurementPlanItem> listProcurementPlanItem = payload.getListProcurementPlanItem();
        listProcurementPlanItem.forEach(item -> item.setProcurementPlanId(exist.getId()));

        List<ProcurementPlanItem> newlistProcurementPlanItem = procurementPlanItemRepository.saveAll(listProcurementPlanItem);

        procurementPlanRepository.save(exist);

        ProcurementPlanDto response = new ProcurementPlanDto();
        response.setProcurementPlan(exist);
        response.setListProcurementPlanItem(listProcurementPlanItem);

        return exist.toDto(exist,newlistProcurementPlanItem);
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

    public Page<ProcurementPlan> customFilter(List<Integer> status, List<Long> departmentId, List<Long> fundingSourceId, List<Integer> year , Pageable pageable, Long companyId) {
        return procurementPlanRepository.customFilter(status,departmentId,fundingSourceId, year, companyId, pageable);
    }




}
