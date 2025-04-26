package com.xdp.repository;

import com.xdp.command.filter.DeliveryOrderFilter;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.DeliveryOrder;
import com.xdp.utils.enums.DeliveryOrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Year;
import java.util.List;
import java.util.Optional;

public interface DeliveryOrderRepository extends BaseRepo<DeliveryOrder, Long> {
    Optional<DeliveryOrder> findByCompanyIdAndId(Long cid, Long deliveryOrderId);

    @Query("select do from DeliveryOrder do " +
            "where do.companyId = :cid " +
            "and (lower(concat(coalesce(do.code, ''), ' ')) " +
            "like lower(concat('%', :#{#filter.search}, '%')) " +
            "or (coalesce(:#{#filter.search}, '#') = '#')) " +
            "and (:#{#filter.uid} IS NULL or do.createBy in :#{#filter.uid}) " +
            "and (:#{#filter.poSupplierId} IS NULL or do.poSupplierId in :#{#filter.poSupplierId}) " +
            "and(:deliveryOrderStatuses is null or do.deliveryOrderStatus in :deliveryOrderStatuses) ")
    Page<DeliveryOrder> filter (Long cid, DeliveryOrderFilter filter, List<DeliveryOrderStatus> deliveryOrderStatuses, Pageable pageable);

    @Query("SELECT COUNT(d) FROM DeliveryOrder d WHERE YEAR(d.createDate) = :year")
    long countByYear(@Param("year") Year year);

}
