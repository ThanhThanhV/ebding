package com.xdp.repository;

import com.xdp.command.filter.DeliveryOrderFilter;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackage;
import com.xdp.model.CostEstimating;
import com.xdp.model.DeliveryOrder;
import com.xdp.utils.enums.DeliveryOrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DeliveryOrderRepository extends BaseRepo<DeliveryOrder, Long> {
    Optional<DeliveryOrder> findByCompanyIdAndStatusAndProcessInstanceId(Long companyId, Integer status, Long processInstanceId);
    Optional<BiddingPackage> findByCode(String code);

    @Query("select do from DeliveryOrder do " +
            "where do.companyId = :cid " +
            "and (lower(concat(coalesce(do.code, ''), ' ')) " +
            "like lower(concat('%', :#{#filter.search}, '%')) " +
            "or (coalesce(:#{#filter.search}, '#') = '#')) " +
            "and (:#{#filter.uid} IS NULL or do.createBy in :#{#filter.uid}) " +
            "and (:#{#filter.vendorCode} IS NULL or do.vendorCode in :#{#filter.vendorCode}) " +
            "and(:deliveryOrderStatuses is null or do.deliveryOrderStatus in :deliveryOrderStatuses) ")
    Page<DeliveryOrder> filter(Long cid, DeliveryOrderFilter filter, List<DeliveryOrderStatus> deliveryOrderStatuses, Pageable pageable);

    boolean existsByCode(String newCode);
}
