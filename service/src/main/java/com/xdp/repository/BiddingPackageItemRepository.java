package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingPackageItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.*;

@Repository
public interface BiddingPackageItemRepository extends BaseRepo<BiddingPackageItem, String> {

    @Query(value = "select bpi " +
            "from BiddingPackageItem bpi " +
//            "where bpi.companyId = :companyId " +
            "where bpi.biddingPackageCode = :biddingPackageCode " +
            "and bpi.status = :status " +
            "ORDER BY bpi.itemNumber " +
            "")
        Page<BiddingPackageItem> findByBiddingPackageCodeAndStatusOrderByItemNumberAsc( String biddingPackageCode, int status, Pageable pageable);

    List<BiddingPackageItem> findByBiddingPackageCodeAndStatusOrderByItemNumberAsc( String biddingPackageCode, int status);

    List<BiddingPackageItem> findByCompanyIdAndBiddingPackageCodeAndStatus(Long companyId, String biddingPackageCode, int status);
    List<BiddingPackageItem> findByCompanyIdAndBiddingPackageCode(Long companyId, String biddingPackageCode);
    List<BiddingPackageItem> findByBiddingPackageCodeAndStatus(String biddingPackageCode, int status);
    Optional<BiddingPackageItem> findByIdAndStatus(String id, int status);

    @Query(value = "select bpi " +
            "from BiddingPackageItem bpi " +
            "where bpi.companyId = :companyId " +
            "and bpi.vendorSelectionPlanId = :vendorSelectionPlanId " +
            "and (((lower(bpi.materialCode)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "or (lower(bpi.materialName) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#'))")
    List<BiddingPackageItem> findByCompanyIdAndVendorSelectionPlanId(@Param("companyId") Long companyId,
                                                                     @Param("vendorSelectionPlanId") Long vendorSelectionPlanId,
                                                                     @Param("query") String query);

    @Query(value = "select bpi " +
            "from BiddingPackageItem bpi " +
            "where bpi.vendorSelectionPlanId = :vendorSelectionPlanId ")
    List<BiddingPackageItem> findVendorSelectionPlanId(
            @Param("vendorSelectionPlanId") Long vendorSelectionPlanId);

    @Query(value = "select bpi " +
            "from BiddingPackageItem bpi " +
            "where bpi.companyId = :companyId " +
            "and bpi.partCode = :partCode " +
            "and bpi.vendorSelectionPlanId = :vendorSelectionPlanId " +
            "and (((lower(bpi.materialCode)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#') " +
            "or (lower(bpi.materialName) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#'))")
    Page<BiddingPackageItem> findByItemsByPart(@Param("companyId") Long companyId,
                                               @Param("vendorSelectionPlanId") Long vendorSelectionPlanId,
                                               @Param("query") String query,
                                               @Param("partCode") String partCode,
                                               Pageable pageable);

    @Query(value = "" +
            "   SELECT id, CAST((quantity - used_quantity) as INTEGER) as remain_quantity from ( " +
            "       SELECT pri.id, sum(bpi.quantity) as used_quantity, pri.quantity " +
            "       from {h-schema}bidding_package_item bpi " +
            "       join {h-schema}purchase_requisition_item pri " +
            "       on bpi.pr_item_id = pri.id " +
            "       where bpi.status = 1 " +
            "       and (bpi.state = 'NORMAL' or bpi.state is null ) " +
            "       and bpi.company_id = :companyId " +
            "       and pri.id in (:prItemIds) " +
            "       group by pri.id, pri.quantity " +
            "   ) p"
            , nativeQuery = true)
    List<Map<String, BigDecimal>> getAvailablePrItemIn(@Param("companyId") Long companyId,
                                                @Param("prItemIds") List<String> prItemIds);

    @Query(value = "" +
            "       SELECT bpi.prItemId as id, sum(bpi.quantity) as quantity " +
            "       from BiddingPackageItem bpi " +
            "       where (bpi.state = 'NORMAL' or bpi.state is null ) " +
            "       and bpi.status = 1 " +
            "       and bpi.companyId = :companyId " +
            "       and bpi.prItemId in (:prItemIds) " +
            "       group by bpi.prItemId " +
            "")
    List<Object[]> getItemByUsedQuantity(@Param("companyId") Long companyId,
                                         @Param("prItemIds") List<String> prItemIds);

    List<BiddingPackageItem> findByCompanyIdAndBiddingPackageCodeAndPartCodeIn(Long companyId, String biddingPackageCode, List<String> partCodes);
    List<BiddingPackageItem> findByCompanyIdAndIdInAndStatus(Long companyId, Set<String> ids, Integer status);

    /** Mã gói có ít nhất 1 dòng hàng thuộc lĩnh vực mua sắm đã chọn (theo lĩnh vực đã lưu trên dòng). */
    @Query("select distinct i.biddingPackageCode from BiddingPackageItem i where i.companyId = :cid and i.shoppingSectorId in :sectorIds")
    List<String> findDistinctPackageCodesBySectorIds(@Param("cid") Long cid, @Param("sectorIds") Collection<Long> sectorIds);

    /** [biddingPackageCode, shoppingSectorId] — lĩnh vực đã lưu trên dòng hàng của các gói (báo cáo chi tiết gói mua sắm). */
    @Query("select distinct i.biddingPackageCode, i.shoppingSectorId from BiddingPackageItem i " +
            "where i.companyId = :cid and i.biddingPackageCode in :codes and i.shoppingSectorId is not null " +
            "order by i.biddingPackageCode, i.shoppingSectorId")
    List<Object[]> findSectorIdsByPackageCodes(@Param("cid") Long cid, @Param("codes") Collection<String> codes);

}
