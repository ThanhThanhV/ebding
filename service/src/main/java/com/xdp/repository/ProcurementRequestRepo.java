package com.xdp.repository;

import com.xdp.dto.ProcurementRequestDetailDto;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementRequest;
import jakarta.persistence.TemporalType;
import org.apache.ibatis.annotations.Param;
import org.joda.time.DateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Temporal;
import org.springframework.stereotype.Repository;

import java.util.Date;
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

    Optional<ProcurementRequest> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status, Long id);

    @Query("select p " +
            " from ProcurementRequest p" +
            " where p.companyId = :companyId" +
            " and (p.processInstanceId = :processInstanceId or (:processInstanceId = 0L and p.id = :id) ) " +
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
            " and (:listCapitalSourceId IS NULL OR pr.capitalSourceId IN :listCapitalSourceId) " +
            " and (pr.createDate >= :fromDueDate or COALESCE(:fromDueDate, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') "
            + " and (pr.createDate <= :toDueDate or COALESCE(:toDueDate, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') "+
            " and (:requestUnitId IS NULL OR pr.requestUnitId IN :requestUnitId) " +
            " and (:priorityId IS NULL OR pr.priorityId IN :priorityId) " +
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
                                    @Param("fromDueDate") Date fromDueDate,
                                    @Param("toDueDate") Date toDueDate,
                                    @Param("requestUnitId") List<String> requestUnitId,
                                    @Param("priorityId") List<String> priorityId,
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

    @Query(value = """
            SELECT pr.request_unit_id AS departmentId,
            pr.pr_code,
            pr.pr_name,
            pr.receiving_date,
            pr.description,
            pr.currency_code,
            mi.name,
            SUM(coalesce(pri.item_total, 0) + coalesce(pri.item_total, 0) * coalesce(pri.tax, 0) / 100),
            SUM(i.total_payment_amount)
            FROM ebidding_service_v2.procurement_request pr
            LEFT JOIN ebidding_service_v2.procurement_request_item pri ON pri.procurement_request_id = pr.id
            LEFT join bpc_md_service.master_index mi on mi.code = pr.fund_code and mi.company_id = pr.company_id
            left join ebidding_service_v2.purchase_order_item poi on poi.pr_code = pr.pr_code
            left join ebidding_service_v2.purchase_order po on po.id = poi.purchase_order_id and po.po_state = 'APPROVED'
            left join ebidding_service_v2.invoice i on i.purchase_order_code = po.purchase_order_code and i.state = 'APPROVED'
            WHERE pr.company_id = :companyId
            AND pr.pr_state = 'APPROVED'
            AND ( pr.request_unit_id in (:departmentIds) or '-1' in (:departmentIds))
            AND DATE(pr.create_date) BETWEEN :fromDate AND :toDate
            GROUP BY pr.request_unit_id, pr.capital_source_id, pr.pr_code, pr.pr_name, pr.receiving_date,
            pr.description, pr.currency_code, mi.name
            """, nativeQuery = true)
    List<Object[]> getReportDetail(
            @Param("companyId") Long companyId,
            @Param("departmentIds") List<String> departmentIds,
            @Param("fromDate") Date fromDate,
            @Param("toDate") Date toDate);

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
            "SUM(CASE WHEN bp.state = :completedState THEN pri.itemTotal ELSE 0 END) as completedValue, " +
            "SUM(CASE WHEN bp.state != :completedState OR bp.state IS NULL THEN pri.itemTotal ELSE 0 END) as notCompletedValue " +
            "FROM ProcurementRequest pr " +
            "JOIN ProcurementRequestItem pri ON pr.id = pri.procurementRequestId " +
            "LEFT JOIN BiddingPackage bp ON pr.prCode = bp.prNumbers " +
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

    long countByCreateDateBetween(Date from, Date to);

    Long countByCompanyId(Long companyId);


}
