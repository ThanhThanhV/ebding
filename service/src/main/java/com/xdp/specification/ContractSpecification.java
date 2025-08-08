package com.xdp.specification;

import com.xdp.model.Contract;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class ContractSpecification {

    public static Specification<Contract> buildSpecification(Long companyId,
                                                             String search,
                                                             List<String> state,
                                                             List<String> vendorIds,
                                                             String contractNumber) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Company ID (bắt buộc)
            predicates.add(criteriaBuilder.equal(root.get("companyId"), companyId));

            // Status (bắt buộc - chỉ lấy active records)
            predicates.add(criteriaBuilder.notEqual(root.get("status"), 0));

            // Search (tìm trong contractName hoặc contractNumber)
            if (search != null && !search.trim().isEmpty()) {
                String searchPattern = "%" + search.toLowerCase() + "%";
                Predicate contractNamePredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("contractName")),
                        searchPattern
                );
                Predicate contractNumberPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("contractNumber")),
                        searchPattern
                );
                predicates.add(criteriaBuilder.or(contractNamePredicate, contractNumberPredicate));
            }

            // Contract Number (exact match)
            if (contractNumber != null && !contractNumber.trim().isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("contractNumber"), contractNumber));
            }

            // Vendor IDs
            if (vendorIds != null && !vendorIds.isEmpty()) {
                predicates.add(root.get("vendorId").in(vendorIds));
            }

            // State
            if (state != null && !state.isEmpty()) {
                predicates.add(root.get("state").in(state));
            }

            // Order by createDate desc
            query.orderBy(criteriaBuilder.desc(root.get("createDate")));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}