package com.xdp.repository;

import com.xdp.dto.ProcurementRequestDetailDto;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementRequest;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface ProcurementRequestRepo extends BaseRepo<ProcurementRequest, Long> {

    List<ProcurementRequest> findByCompanyIdAndPrCodeInAndStatus(Long companyId, List<String> codes, Integer status);
    List<ProcurementRequest> findAllByCompanyIdAndStatus(Long companyId, Integer status);
    Optional<ProcurementRequest> findByPrCode(String prCode);
    List<ProcurementRequest> findByPrCodeInAndPrState(List<String> prCode, String prState);
    Optional<ProcurementRequest> findByCompanyIdAndPrCode(Long companyId, String prCode);
    List<ProcurementRequest> findByCompanyIdAndPrCodeIn(Long companyId, List<String> codes);

    @Query("SELECT pr FROM ProcurementRequest pr WHERE pr.companyId = :companyId AND pr.status = :status " +
            "AND (:prType IS NULL OR pr.prType = :prType)")
    List<ProcurementRequest> listByCompanyIdAndStatusAndPrType(Long companyId, Integer status, Integer prType);

    boolean existsByCompanyIdAndPrCode(Long companyId, String prCode);

    Optional<ProcurementRequest> findByCompanyIdAndStatusAndId(Long cid, Integer status, Long id);

    /**
     * Giành quyền đồng bộ YCMS sang PR scm-po: hai lần chạy cùng lúc (tự động + bấm tay) không gọi scm-po song song.
     * Lần đang chạy quá {@code staleBefore} coi như đã chết và cho giành lại.
     *
     * @return 1 nếu giành được, 0 nếu không
     */
    @org.springframework.data.jpa.repository.Modifying(clearAutomatically = true, flushAutomatically = true)
    @org.springframework.transaction.annotation.Transactional
    @Query("""
    UPDATE ProcurementRequest pr
       SET pr.scmSyncState = :syncing, pr.scmSyncedAt = :now, pr.scmSyncMessage = NULL
     WHERE pr.id = :id
       AND pr.companyId = :companyId
       AND (pr.scmSyncState IS NULL OR pr.scmSyncState <> :syncing OR pr.scmSyncedAt < :staleBefore)
    """)
    int claimScmSync(@org.springframework.data.repository.query.Param("companyId") Long companyId,
                     @org.springframework.data.repository.query.Param("id") Long id,
                     @org.springframework.data.repository.query.Param("syncing") String syncing,
                     @org.springframework.data.repository.query.Param("now") Instant now,
                     @org.springframework.data.repository.query.Param("staleBefore") Instant staleBefore);

    /**
     * YCMS cần thử đồng bộ lại sang PR scm-po: đang ở trạng thái duyệt, lần gần nhất lỗi (hoặc kẹt SYNCING quá
     * {@code staleBefore}) và YCMS được duyệt / sửa không cũ hơn {@code since} — mốc theo modifiedDate của YCMS (các
     * câu UPDATE đồng bộ không đụng cột này) để mỗi lần thử lại không tự kéo dài cửa sổ. Mỗi phần tử = [companyId, id].
     */
    @Query("""
    SELECT pr.companyId, pr.id
      FROM ProcurementRequest pr
     WHERE pr.status = 1
       AND pr.prState IN :states
       AND COALESCE(pr.modifiedDate, pr.scmSyncedAt) > :since
       AND (pr.scmSyncState = :failed OR (pr.scmSyncState = :syncing AND pr.scmSyncedAt < :staleBefore))
     ORDER BY pr.scmSyncedAt
    """)
    List<Object[]> findScmSyncRetry(@org.springframework.data.repository.query.Param("states") Collection<String> states,
                                    @org.springframework.data.repository.query.Param("failed") String failed,
                                    @org.springframework.data.repository.query.Param("syncing") String syncing,
                                    @org.springframework.data.repository.query.Param("staleBefore") Instant staleBefore,
                                    @org.springframework.data.repository.query.Param("since") Instant since,
                                    Pageable pageable);

    /** Ghi kết quả đồng bộ PR scm-po, chỉ đụng các cột đồng bộ. Mã/id null (lần lỗi) thì giữ giá trị cũ. */
    @org.springframework.data.jpa.repository.Modifying(clearAutomatically = true, flushAutomatically = true)
    @org.springframework.transaction.annotation.Transactional
    @Query("""
    UPDATE ProcurementRequest pr
       SET pr.scmSyncState = :state,
           pr.scmPrCode = COALESCE(:scmPrCode, pr.scmPrCode),
           pr.scmPrId = COALESCE(:scmPrId, pr.scmPrId),
           pr.scmSyncMessage = :message, pr.scmSyncedAt = :now
     WHERE pr.id = :id
       AND pr.companyId = :companyId
    """)
    int markScmSyncResult(@org.springframework.data.repository.query.Param("companyId") Long companyId,
                          @org.springframework.data.repository.query.Param("id") Long id,
                          @org.springframework.data.repository.query.Param("state") String state,
                          @org.springframework.data.repository.query.Param("scmPrCode") String scmPrCode,
                          @org.springframework.data.repository.query.Param("scmPrId") Long scmPrId,
                          @org.springframework.data.repository.query.Param("message") String message,
                          @org.springframework.data.repository.query.Param("now") Instant now);

    @Query("select p " +
            " from ProcurementRequest p" +
            " where p.companyId = :companyId" +
            " and (p.id  = :id or (:id = 0L and p.processInstanceId = :processInstanceId)) ")
    Optional<ProcurementRequest> findByCompanyIdAndIdOrProcessInstanceId(@Param("companyId") Long companyId,
                                                                         @Param("id") Long id,
                                                                         @Param("processInstanceId") Long processInstanceId);

    @Query(value = "select pr " +
            "from ProcurementRequest as pr " +
            "left join Share s " +
            "on s.status = 1 and ((str(pr.id) = s.refId and s.refType = 'ProcurementRequest')"+
            "or (pr.prCode = s.refId and s.refType = 'BiddingPackage' and :follow = 1)) " +
            "where pr.companyId = :companyId " +
            "  and pr.status = 1 " +
            "  and (" +
            "  (lower(pr.prCode) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
            "  or (lower(pr.prName) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
            "  ) " +
            " and (:listState IS NULL OR pr.prState IN :listState) " +
            " and (:createdBys IS NULL OR pr.createBy IN :createdBys) " +
            " and (:orderTypeIds IS NULL OR pr.orderTypeId IN :orderTypeIds) " +
            " and (:listCapitalSourceId IS NULL OR pr.fundCode IN :listCapitalSourceId) " +
            " and (coalesce(:fromDueDate, null) is null or pr.createDate >= :fromDueDate)" +
            " and (coalesce(:toDueDate, null) is null or pr.createDate <= :toDueDate)" +
            " and (:requestUnitId IS NULL OR pr.requestUnitId IN :requestUnitId) " +
            " and (:priorityId IS NULL OR pr.priorityId IN :priorityId) " +
            " and (:filterSector = 0 OR exists (select 1 from ProcurementRequestItem pri " +
            "      where pri.procurementRequestId = pr.id and pri.shoppingSectorId IN :shoppingSectorIds)) " +
            "  and ((s.grantType = 'User' and s.grantId in (:userIds)) " +
            "       or (s.grantType = 'Group' and s.grantId in (:groups)) " +
            "       or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) " +
            "      or pr.createBy in (:userIds) or COALESCE(:full, 0) = 1) " +
            "order by pr.createDate desc")
    Page<ProcurementRequest> search(@Param("companyId") Long companyId,
                                    @Param("filter") String filter,
                                    @Param("listState") List<String> listState,
                                    @Param("createdBys") List<String> createdBys,
                                    @Param("orderTypeIds") List<String> orderTypeIds,
                                    @Param("listCapitalSourceId") List<String> listCapitalSourceId,
                                    @Param("fromDueDate") Instant fromDueDate,
                                    @Param("toDueDate") Instant toDueDate,
                                    @Param("requestUnitId") List<String> requestUnitId,
                                    @Param("priorityId") List<String> priorityId,
                                    @Param("filterSector") Integer filterSector,
                                    @Param("shoppingSectorIds") Collection<Long> shoppingSectorIds,
                                    @Param("full")Integer full,
                                    @Param("userIds")List<String> userIds,
                                    @Param("groups")List<String> groups,
                                    @Param("follow")Integer  follow,
                                    @Param("orgId")String orgId,
                                    Pageable pageable);

    @Query(value = "select pr " +
            "from ProcurementRequest as pr " +
            "where pr.companyId = :companyId " +
            "and pr.id in :ids " +
            "order by pr.createDate desc")
    List<ProcurementRequest> searchByIds(@Param("companyId") Long companyId,
                                         @Param("ids") List<Long> ids);

    // Gom tổng item / invoice trong subquery trước khi join để không nhân dòng chéo, mọi bước đều lọc company_id
    @Query(value = """
            WITH pri_sum AS (
                SELECT procurement_request_id,
                       SUM(coalesce(item_total, 0) + coalesce(item_total, 0) * coalesce(tax, 0) / 100) AS pri_total
                FROM ebidding_service_v2.procurement_request_item
                WHERE company_id = :companyId
                GROUP BY procurement_request_id
            ),
            inv_sum AS (
                SELECT x.pr_code, SUM(i.total_payment_amount) AS inv_total
                FROM (
                    SELECT DISTINCT poi.pr_code, po.purchase_order_code, po.company_id
                    FROM ebidding_service_v2.purchase_order_item poi
                    JOIN ebidding_service_v2.purchase_order po
                      ON po.id = poi.purchase_order_id AND po.po_state = 'APPROVED' AND po.company_id = :companyId
                    WHERE poi.company_id = :companyId
                ) x
                JOIN ebidding_service_v2.invoice i
                  ON i.purchase_order_code = x.purchase_order_code AND i.company_id = x.company_id AND i.state = 'APPROVED'
                GROUP BY x.pr_code
            )
            SELECT pr.request_unit_id AS departmentId,
            pr.pr_code,
            pr.pr_name,
            pr.receiving_date,
            pr.description,
            pr.currency_code,
            mi.name,
            ps.pri_total,
            ins.inv_total
            FROM ebidding_service_v2.procurement_request pr
            LEFT JOIN pri_sum ps ON ps.procurement_request_id = pr.id
            LEFT JOIN bpc_md_service.master_index mi on mi.code = pr.fund_code and mi.company_id = pr.company_id
            LEFT JOIN inv_sum ins ON ins.pr_code = pr.pr_code
            WHERE pr.company_id = :companyId
            AND pr.pr_state = 'APPROVED'
            AND ( pr.request_unit_id in (:departmentIds) or '-1' in (:departmentIds))
            AND DATE(pr.create_date) BETWEEN :fromDate AND :toDate
            """, nativeQuery = true)
    List<Object[]> getReportDetail(
            @Param("companyId") Long companyId,
            @Param("departmentIds") List<String> departmentIds,
            @Param("fromDate") java.time.LocalDate fromDate,
            @Param("toDate") java.time.LocalDate toDate);

    // Báo cáo chi tiết gói mua sắm: tổng item_total (không thuế) theo PR, lấy 1 lần cho cả trang gói
    @Query(value = """
            SELECT pr.id, pr.pr_code, pr.request_unit_id, SUM(pri.item_total) AS total
            FROM ebidding_service_v2.procurement_request pr
            JOIN ebidding_service_v2.procurement_request_item pri
              ON pri.procurement_request_id = pr.id AND pri.company_id = :companyId AND pri.status = 1
            WHERE pr.company_id = :companyId
            AND pr.status = 1
            AND pr.pr_code IN (:codes)
            GROUP BY pr.id, pr.pr_code, pr.request_unit_id
            """, nativeQuery = true)
    List<Object[]> sumItemTotalByPrCodes(
            @Param("companyId") Long companyId,
            @Param("codes") List<String> codes);

    @Query(value = "SELECT pr.prCode AS prCode, SUM(pri.itemTotal) AS totalItemCost " +
            "FROM ProcurementRequest pr " +
            "JOIN ProcurementRequestItem pri ON pr.id = pri.procurementRequestId " +
            "WHERE pr.prCode IN (" +
            "    SELECT DISTINCT bp.prNumbers " +
            "    FROM BiddingPackage bp " +
            "    WHERE bp.state = 'VENDOR_SELECTION_COMPLETE' " +
            ") " +
            "GROUP BY pr.id")
    List<Map<String, Object>> getAllCompleted();

    @Query(value = "SELECT " +
            "pr.requestUnitId as department, " +
            "YEAR(pr.startDate) as year, " +
            "SUM(pri.itemTotal) as totalValue, " +
            // prNumbers là CSV mã PR → so khớp theo phần tử, cùng company
            "SUM(CASE WHEN EXISTS (" +
            "    SELECT 1 FROM BiddingPackage bp " +
            "    WHERE bp.companyId = pr.companyId AND bp.status = 1 AND bp.state = :completedState " +
            "      AND CONCAT(',', REPLACE(bp.prNumbers, ' ', ''), ',') LIKE CONCAT('%,', pr.prCode, ',%')" +
            ") THEN pri.itemTotal ELSE 0 END) as completedValue, " +
            "SUM(CASE WHEN NOT EXISTS (" +
            "    SELECT 1 FROM BiddingPackage bp " +
            "    WHERE bp.companyId = pr.companyId AND bp.status = 1 AND bp.state = :completedState " +
            "      AND CONCAT(',', REPLACE(bp.prNumbers, ' ', ''), ',') LIKE CONCAT('%,', pr.prCode, ',%')" +
            ") THEN pri.itemTotal ELSE 0 END) as notCompletedValue " +
            "FROM ProcurementRequest pr " +
            "JOIN ProcurementRequestItem pri ON pr.id = pri.procurementRequestId AND pri.companyId = :companyId " +
            "WHERE pr.companyId = :companyId " +
            "AND pr.requestUnitId IN :departments " +
            "AND YEAR(pr.startDate) BETWEEN :fromYear AND :toYear " +
            "AND pr.prState = :state " +
//            "AND pri.accountId IS NOT NULL AND pri.accountId != '' " +
            "GROUP BY pr.requestUnitId, YEAR(pr.startDate)")
    List<ProcurementSummaryProjection> getProcurementSummaryData(
            @Param("companyId") Long companyId,
            @Param("departments") List<String> departments,
            @Param("fromYear") Integer fromYear,
            @Param("toYear") Integer toYear,
            @Param("state") String state,
            @Param("completedState") String completedState
    );

//    @Query(value = "SELECT " +
//            "COALESCE(pri.accountId, '') as accountId, " +
//            "COALESCE(MONTH(pr.startDate), 0) as month, " +
//            "COALESCE(CASE " +
//            "    WHEN MONTH(pr.startDate) BETWEEN 1 AND 3 THEN 'Q1' " +
//            "    WHEN MONTH(pr.startDate) BETWEEN 4 AND 6 THEN 'Q2' " +
//            "    WHEN MONTH(pr.startDate) BETWEEN 7 AND 9 THEN 'Q3' " +
//            "    ELSE 'Q4' " +
//            "END, 'Q4') as quarter, " +
//            "COALESCE(YEAR(pr.startDate), 0) as year, " +
//            "SUM(COALESCE(pri.itemTotal, 0)) as totalAmount " +
//            "FROM ProcurementRequest pr " +
//            "JOIN ProcurementRequestItem pri ON pr.id = pri.procurementRequestId " +
//            "WHERE pr.companyId = :companyId " +
//            "AND pr.requestUnitId = :departmentId " +
//            "AND YEAR(pr.startDate) = :year " +
//            "AND pr.prState = :state " +
//            "AND pri.accountId IS NOT NULL AND pri.accountId != '' " +
//            "GROUP BY pri.accountId, " +
//            "         MONTH(pr.startDate), " +
//            "         CASE " +
//            "             WHEN MONTH(pr.startDate) BETWEEN 1 AND 3 THEN 'Q1' " +
//            "             WHEN MONTH(pr.startDate) BETWEEN 4 AND 6 THEN 'Q2' " +
//            "             WHEN MONTH(pr.startDate) BETWEEN 7 AND 9 THEN 'Q3' " +
//            "             ELSE 'Q4' " +
//            "         END, " +
//            "         YEAR(pr.startDate)")
//    List<BudgetReportProjection> getBudgetUtilizationData(
//            @Param("companyId") Long companyId,
//            @Param("departmentId") String departmentId,
//            @Param("year") Integer year,
//            @Param("state") String state
//    );

    List<ProcurementRequest> findByCompanyIdAndStatusAndIdIn(Long companyId, Integer status, List<Long> ids);

    List<ProcurementRequest> findByPrCodeIn(List<String> code);


    @Query(value = "select distinct pr " +
            "from ProcurementRequest pr " +
            "join PolicyAndDeploy p " +
            "on p.procurementRequestCode = pr.prCode " +
            "and p.padState = 'APPROVED' " +
            "and pr.companyId =:companyId ")
    List<ProcurementRequest> getAllByTaskForce(
            @Param("companyId") Long companyId);

    long countByCreateDateBetween(Instant from, Instant to);

    Long countByCompanyId(Long companyId);


}
