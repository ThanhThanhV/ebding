package com.xdp.service;

import com.xdp.dto.ProcurementPlanDto;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.model.ProcurementPlan;
import com.xdp.repository.ProcurementPlanRepository;
import com.xdp.specification.ProcurementPlanSpecification;
import lombok.AllArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.awt.print.Pageable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ProcurementPlanService {

    private ProcurementPlanRepository procurementPlanRepository;

    public ProcurementPlan createProcurementPlan(ProcurementPlanDto payload, String userId) {
        ProcurementPlan procurementPlan = MapperUtils.map(payload, ProcurementPlan.class);
        procurementPlan.setStatus(1);
        procurementPlan.setCreateBy(userId);
        procurementPlan.setCreateDate(new Date());
        return procurementPlanRepository.save(procurementPlan);
    }

    public Optional<ProcurementPlan> getProcurementPlanById(String id) {
        return procurementPlanRepository.findById(id);
    }

//    public Page<ProcurementPlan> getAllProcurementPlans(Pageable pageable) {
//        return repository.findAll(pageable);
//    }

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

    public Page<ProcurementPlan> getFilteredProcurementPlans(
            String procurementPlanCode,
            String procurementPlanName,
            String year,
            BigDecimal estimatedAmount,
            String fundingSourceId,
            String responsibleUnitId,
            String createBy,
            Integer status,
            Pageable pageable) {

        Specification<ProcurementPlan> specification = ProcurementPlanSpecification.filter(
                procurementPlanCode,
                procurementPlanName,
                year,
                estimatedAmount,
                fundingSourceId,
                responsibleUnitId,
                createBy,
                status);

        return procurementPlanRepository.findAll(specification, (org.springframework.data.domain.Pageable) pageable);
    }

}
