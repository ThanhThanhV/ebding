package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementRequest;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProcurementRequestRepo extends BaseRepo<ProcurementRequest, Long> {
    List<ProcurementRequest> findAllByCompanyIdAndStatus(Long companyId, Integer status);

    @Query("SELECT pr FROM ProcurementRequest pr WHERE pr.companyId = :companyId AND pr.status = :status " +
            "AND (:prType IS NULL OR pr.prType = :prType)")
    List<ProcurementRequest> listByCompanyIdAndStatusAndPrType(Long companyId, Integer status, Integer prType);

    boolean existsByCompanyIdAndPrCode(Long companyId, String prCode);

    Optional<ProcurementRequest> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status, Long id);

    @Query(value = "select pr " +
            "from ProcurementRequest as pr " +
            "where pr.companyId = :companyId " +
            "  and pr.status = 1 " +
            "  and (" +
            "  (lower(pr.prCode) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
            "  or (lower(pr.prName) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
            "  ) " +
            " and (:listState IS NULL OR pr.prState IN :listState) " +
            " and (:listCapitalSourceId IS NULL OR pr.capitalSourceId IN :listCapitalSourceId) " +
            " and (:requestUnitId IS NULL OR pr.requestUnitId IN :requestUnitId) " +
            " and (:priorityId IS NULL OR pr.priorityId IN :priorityId) " +
            "order by pr.createDate desc")
    Page<ProcurementRequest> search(@Param("companyId") Long companyId,
                                    @Param("filter") String filter,
                                    @Param("listState") List<String> listState,
                                    @Param("listCapitalSourceId") List<String> listCapitalSourceId,
                                    @Param("requestUnitId") List<String> requestUnitId,
                                    @Param("priorityId") List<String> priorityId,
                                    Pageable pageable);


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
}
