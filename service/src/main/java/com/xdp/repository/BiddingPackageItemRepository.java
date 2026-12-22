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

    /**
     * Id các dòng PR scm-po ứng với dòng của gói: dòng gói -> pr_item_id (purchase_requisition_item)
     * -> procurement_request_item_id (dòng YCMS) -> scm_pr_line_id (dòng PR scm-po).
     * Không lọc trạng thái purchase_requisition_item: sửa YCMS xoá mềm rồi tạo lại dòng, dòng cũ vẫn giữ liên kết.
     */
    @Query(value = """
            SELECT DISTINCT pri.scm_pr_line_id
            FROM {h-schema}bidding_package_item bpi
            JOIN {h-schema}purchase_requisition_item pqi
              ON pqi.id = bpi.pr_item_id
            JOIN {h-schema}procurement_request_item pri
              ON pri.id = pqi.procurement_request_item_id
             AND pri.company_id = bpi.company_id
            WHERE bpi.company_id = :companyId
              AND bpi.bidding_package_code = :code
              AND bpi.status = 1
              AND (bpi.state = 'NORMAL' OR bpi.state IS NULL)
              AND pri.status = 1
              AND pri.scm_pr_line_id IS NOT NULL
            """, nativeQuery = true)
    List<Long> findScmPrLineIdsByPackage(@Param("companyId") Long companyId, @Param("code") String code);

    /**
     * Từng dòng còn hiệu lực của gói kèm id dòng PR scm-po (null nếu chưa nối được):
     * [0] id dòng gói, [1] mã YCMS (division_ref_no), [2] mã hàng, [3] scm_pr_line_id.
     * Cùng chuỗi nối với findScmPrLineIdsByPackage; dùng cho lập PO theo hợp đồng và prefill hợp đồng.
     */
    @Query(value = """
            SELECT bpi.id, bpi.division_ref_no, bpi.material_code, pri.scm_pr_line_id
            FROM {h-schema}bidding_package_item bpi
            LEFT JOIN {h-schema}purchase_requisition_item pqi
              ON pqi.id = bpi.pr_item_id
            LEFT JOIN {h-schema}procurement_request_item pri
              ON pri.id = pqi.procurement_request_item_id
             AND pri.company_id = bpi.company_id
             AND pri.status = 1
            WHERE bpi.company_id = :companyId
              AND bpi.bidding_package_code = :code
              AND bpi.status = 1
              AND (bpi.state = 'NORMAL' OR bpi.state IS NULL)
            """, nativeQuery = true)
    List<Object[]> findScmPrLinesByPackage(@Param("companyId") Long companyId, @Param("code") String code);

    /** Số dòng còn hiệu lực của gói (để báo dòng nào chưa nối được sang PR scm-po). */
    @Query(value = """
            SELECT COUNT(*)
            FROM {h-schema}bidding_package_item bpi
            WHERE bpi.company_id = :companyId
              AND bpi.bidding_package_code = :code
              AND bpi.status = 1
              AND (bpi.state = 'NORMAL' OR bpi.state IS NULL)
            """, nativeQuery = true)
    long countActiveByPackage(@Param("companyId") Long companyId, @Param("code") String code);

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
