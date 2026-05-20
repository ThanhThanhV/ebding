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
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DeliveryOrderRepository extends BaseRepo<DeliveryOrder, Long> {
    Optional<DeliveryOrder> findByCompanyIdAndStatusAndProcessInstanceId(Long companyId, Integer status, Long processInstanceId);
    List<DeliveryOrder> findByReferenceObjectIdIn(List<Long> referenceObjectId);
    Optional<BiddingPackage> findByCode(String code);

    @Query("select do from DeliveryOrder do " +
            "where do.companyId = :cid " +
            "and (lower(concat(coalesce(do.code, ''), ' ')) " +
            "like lower(concat('%', :#{#filter.search}, '%')) " +
            "or (coalesce(:#{#filter.search}, '#') = '#')) " +
            "and (:#{#filter.uid} IS NULL or do.createBy in :#{#filter.uid}) " +
            "and (:#{#filter.vendorCode} IS NULL or do.vendorCode in :#{#filter.vendorCode}) " +
//            "and (:#{#filter.vendorCodelist} IS NULL or do.vendorCode in :#{#filter.vendorCodelist}) " +
            "and(:vendorCodelist is null or do.vendorCode in :vendorCodelist) " +
            "and(:createdByIds is null or do.createBy in :createdByIds) " +
            "and (do.createDate >= :fromDueDate or COALESCE(:fromDueDate, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            "and (do.createDate <= :toDueDate or COALESCE(:toDueDate, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +                "and(:deliveryOrderStatuses is null or do.deliveryOrderStatus in :deliveryOrderStatuses) " +
            "and(do.createBy in (:userIds) or COALESCE(:full, 0) = 1)" +
            "or (:follow = 1 and :referenceObjectId is not null and do.referenceObjectId in (:referenceObjectId)) " +
            "order by do.createDate desc")
    Page<DeliveryOrder> filter(Long cid, DeliveryOrderFilter filter, List<DeliveryOrderStatus> deliveryOrderStatuses,
                               @Param("full")Integer full,
                               @Param("createdByIds") List<String> createdByIds,
                               @Param("vendorCodelist") List<String> vendorCodelist,

                               @Param("fromDueDate") Instant fromDueDate,
                               @Param("toDueDate") Instant toDueDate,
                               @Param("userIds")List<String> userIds,
                               @Param("follow")Integer  follow,
                               @Param("referenceObjectId") List<Long> referenceObjectId,
                               Pageable pageable);

    boolean existsByCode(String newCode);
}
