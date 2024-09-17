package com.xdp.service;

import com.xdp.dto.ProcurementPlanDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.ProcurementPlan;
import com.xdp.repository.ProcurementPlanRepository;
import lombok.AllArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ProcurementPlanService {

    private ProcurementPlanRepository procurementPlanRepository;

    public ProcurementPlan createProcurementPlan(ProcurementPlanDto payload, String userId) throws Exception {

        boolean exists = procurementPlanRepository.existsByProcurementPlanCode(payload.getProcurementPlanCode());

        if (exists) {
            throw new Exception("Procurement Plan Code already exists");
        }

        ProcurementPlan procurementPlan = MapperUtils.map(payload, ProcurementPlan.class);
        procurementPlan.setStatus(1);
        procurementPlan.setCreateBy(userId);
        procurementPlan.setCreateDate(new Date());
        return procurementPlanRepository.save(procurementPlan);
    }

    public Optional<ProcurementPlan> findById(String id) {
        return procurementPlanRepository.findById(id);
    }


    public ProcurementPlan updateProcurementPlan(String id, ProcurementPlanDto payload, String userId) {
        ProcurementPlan procurementPlan = procurementPlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        procurementPlan.setProcurementPlanCode(payload.getProcurementPlanCode());
        procurementPlan.setProcurementPlanName(payload.getProcurementPlanName());
        procurementPlan.setYear(payload.getYear());
        procurementPlan.setEstimatedAmount(payload.getEstimatedAmount());
        procurementPlan.setFundingSourceId(payload.getFundingSourceId());
        procurementPlan.setResponsibleUnitId(payload.getResponsibleUnitId());
        procurementPlan.setUpdateBy(userId);

        return procurementPlanRepository.save(procurementPlan);
    }




    public ProcurementPlan updateStatus(String id, Integer status, String userId) {
        ProcurementPlan procurementPlan = procurementPlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProcurementPlan not found with id: " + id));

        procurementPlan.setStatus(status);
        procurementPlan.setUpdateBy(userId);
        procurementPlan.setUpdateDate(new Date());

        return procurementPlanRepository.save(procurementPlan);
    }

    public Page<ProcurementPlan> filter(
            String procurementPlanCode, String procurementPlanName,
            String year,
            BigDecimal estimatedAmountMin, BigDecimal estimatedAmountMax,
            String fundingSourceId, String responsibleUnitId,
            Date createDateStart, Date createDateEnd, Date updateDateStart, Date updateDateEnd,
            Integer status,
            Pageable pageable) {

        return procurementPlanRepository.customFilter(
                procurementPlanCode,
                procurementPlanName,
                year,
//                estimatedAmountMin, estimatedAmountMax,
                fundingSourceId,
                responsibleUnitId,
//                createDateStart, createDateEnd,
//                updateDateStart, updateDateEnd, status,
                pageable);
    }

}
