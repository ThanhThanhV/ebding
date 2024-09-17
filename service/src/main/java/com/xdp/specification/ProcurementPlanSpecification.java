package com.xdp.specification;

import com.xdp.model.ProcurementPlan;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProcurementPlanSpecification {
    public static Specification<ProcurementPlan> filter(
            String procurementPlanCode,
            String procurementPlanName,
            String year,
            BigDecimal estimatedAmount,
            String fundingSourceId,
            String responsibleUnitId,
            String createBy,
            Integer status) {

        return (Root<ProcurementPlan> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();

            if (procurementPlanCode != null && !procurementPlanCode.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("procurementPlanCode"), "%" + procurementPlanCode + "%"));
            }
            if (procurementPlanName != null && !procurementPlanName.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("procurementPlanName"), "%" + procurementPlanName + "%"));
            }
            if (year != null && !year.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("year"), "%" + year + "%"));
            }
            if (estimatedAmount != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("estimatedAmount"), estimatedAmount));
            }
            if (fundingSourceId != null && !fundingSourceId.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("fundingSourceId"), fundingSourceId));
            }
            if (responsibleUnitId != null && !responsibleUnitId.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("responsibleUnitId"), responsibleUnitId));
            }
            if (createBy != null && !createBy.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("createBy"), createBy));
            }
            if (status != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("status"), status));
            }

            return predicate;
        };
    }
}
