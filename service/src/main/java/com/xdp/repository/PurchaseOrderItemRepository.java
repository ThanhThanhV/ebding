package com.xdp.repository;

import com.xdp.dto.PurchaseOrderOfPrInterface;
import com.xdp.dto.PurchaseOrderStatByPrInterface;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PurchaseOrderItem;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface PurchaseOrderItemRepository extends BaseRepo<PurchaseOrderItem, Long> {
    List<PurchaseOrderItem> findAllByPurchaseOrderId(Long purchaseOrderid);
    List<PurchaseOrderItem> findAllByPurchaseOrderIdIn(Set<Long> purchaseOrderIds);

//    @Query("select po.id as purchaseOrderId, " +
//            "po.purchaseOrderCode as purchaseOrderCode, " +
//            "po.purchaseOrderName as purchaseOrderName, " +
//            "po.orderDate as orderDate, " +
//            "po.poState as state, " +
//            "po.vendorCode as vendorCode, " +
//            "min(poi.currencyCode) as currencyCode, " +
//            "sum(poi.quantity) as quantity, " +
//            "sum(poi.totalAmount) as totalAmount " +
//            "from PurchaseOrderItem poi " +
//            "join PurchaseOrder po on po.id = poi.purchaseOrderId " +
//            "where poi.companyId = :companyId " +
//            "and poi.status = 1 " +
//            "and po.status = 1 " +
//            "and poi.prCode in (:prCodes) " +
//            "group by po.id, po.purchaseOrderCode, po.purchaseOrderName, po.orderDate, po.poState, po.vendorCode " +
//            "order by po.orderDate desc")
//    List<PurchaseOrderOfPrInterface> findPurchaseOrdersByPrCodes(@Param("companyId") Long companyId,
//                                                                 @Param("prCodes") List<String> prCodes);

    @Query("select poi.prCode as prCode, " +
            "count(distinct po.id) as totalPurchaseOrder, " +
            "sum(poi.quantity) as totalQuantity, " +
            "sum(poi.totalAmount) as totalAmount " +
            "from PurchaseOrderItem poi " +
            "join PurchaseOrder po on po.id = poi.purchaseOrderId " +
            "where poi.companyId = :companyId " +
            "and poi.status = 1 " +
            "and po.status = 1 " +
            "and po.poState = 'APPROVED' " +
            "and poi.prCode in (:prCodes) " +
            "group by poi.prCode")
    List<PurchaseOrderStatByPrInterface> summarizeByPrCodes(@Param("companyId") Long companyId,
                                                            @Param("prCodes") List<String> prCodes);

//    @Query("select poi.prCode as prCode, " +
//            "po.id as purchaseOrderId, " +
//            "poi.purchaseOrderItemCode as itemCode, "+
//            "poi.quantity as quantity, " +
//            "poi.totalAmount as totalAmount " +
//            "from PurchaseOrderItem poi " +
//            "join PurchaseOrder po on po.id = poi.purchaseOrderId " +
//            "where poi.companyId = :companyId " +
//            "and poi.status = 1 " +
//            "and po.status = 1 " +
//            "and poi.prCode in (:prCodes) " +
//            "group by poi.prCode")
//    List<PurchaseOrderStatByPrInterface> findDetailPurchaseOrderByPrCodes(@Param("companyId") Long companyId,
//                                                            @Param("prCodes") List<String> prCodes);

    @Query("select po.id as purchaseOrderId, " +
            "po.purchaseOrderCode as purchaseOrderCode, " +
            "po.purchaseOrderName as purchaseOrderName, " +
            "po.orderDate as orderDate, " +
            "po.poState as state, " +
            "po.vendorCode as vendorCode, " +
            "poi.purchaseOrderItemCode as itemCode, "+
            "poi.currencyCode as currencyCode, " +
            "poi.quantity as quantity, " +
            "poi.totalAmount as totalAmount " +
            "from PurchaseOrderItem poi " +
            "join PurchaseOrder po on po.id = poi.purchaseOrderId " +
            "where poi.companyId = :companyId " +
            "and poi.status = 1 " +
            "and po.status = 1 " +
            "and po.poState = 'APPROVED' " +
            "and poi.prCode in (:prCodes) " +
//            "group by po.id, po.purchaseOrderCode, po.purchaseOrderName, po.orderDate, po.poState, po.vendorCode " +
            "order by po.orderDate desc")
    List<PurchaseOrderOfPrInterface> findPurchaseOrdersByPrCodes(@Param("companyId") Long companyId,
                                                                 @Param("prCodes") List<String> prCodes);
}
