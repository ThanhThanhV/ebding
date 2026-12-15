package com.xdp.repository;

import com.xdp.command.filter.DeliveryOrderFilter;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackage;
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
    Optional<DeliveryOrder> findByCompanyIdAndStatusAndId(Long companyId, Integer status, Long processInstanceId);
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
            " and (coalesce(:fromDueDate, null) is null or do.createDate >= :fromDueDate)" +
            " and (coalesce(:toDueDate, null) is null or do.createDate <= :toDueDate)" +
            "and(:deliveryOrderStatuses is null or do.deliveryOrderStatus in :deliveryOrderStatuses) " +
            "and (:sectorFilter = 0 or exists (select 1 from DeliveryOrderItem doi where doi.deliveryOrderId = do.id " +
            "     and doi.shoppingSectorId in :sectorIds)) " +
            "and(do.createBy in (:userIds) or COALESCE(:full, 0) = 1)" +
            "or (:follow = 1 and :referenceObjectId is not null and do.referenceObjectId in (:referenceObjectId)) " +
            "order by do.createDate desc")
    Page<DeliveryOrder> filter(Long cid, DeliveryOrderFilter filter, List<DeliveryOrderStatus> deliveryOrderStatuses,
                               @Param("full")Integer full,
                               @Param("createdByIds") List<String> createdByIds,
                               @Param("vendorCodelist") List<String> vendorCodelist,

                               @Param("fromDueDate") Instant fromDueDate,
                               @Param("toDueDate") Instant toDueDate,
                               @Param("sectorFilter") Integer sectorFilter,
                               @Param("sectorIds") java.util.Collection<Long> sectorIds,
                               @Param("userIds")List<String> userIds,
                               @Param("follow")Integer  follow,
                               @Param("referenceObjectId") List<Long> referenceObjectId,
                               Pageable pageable);

    boolean existsByCode(String newCode);
}
