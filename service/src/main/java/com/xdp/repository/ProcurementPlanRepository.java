package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ProcurementPlan;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProcurementPlanRepository extends BaseRepo<ProcurementPlan, Long> {

    Optional<ProcurementPlan> findByIdAndCompanyId(Long id, Long companyId);

    boolean existsByPlanCodeAndCompanyId(String planCode, Long cid);

    Optional<ProcurementPlan> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status , Long id);

    List<ProcurementPlan> findAllByCompanyIdAndStatus(Long companyId, Integer status);

    @Query(value = "select pr " +
            "from ProcurementPlan as pr " +
            "where pr.companyId = :companyId " +
            "  and pr.status = 1 " +
            "  and (:year IS NULL OR pr.year = :year) " +
            "  and (" +
            "  (lower(pr.planCode) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
            "  or (lower(pr.planName) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
            "  ) " +
            " and (:departmentId IS NULL OR pr.departmentId IN :departmentId) " +
            " and (:fundingSourceId IS NULL OR pr.fundingSourceId IN :fundingSourceId)" +
            " and (:status IS NULL OR pr.status IN :status) " +
            " and (:ppState IS NULL OR pr.ppState IN :ppState) " +
            " order by pr.createDate desc")
    Page<ProcurementPlan> search(@Param("companyId") Long companyId,
                                    @Param("filter") String filter,
                                    @Param("status") List<Integer> status,
                                    @Param("departmentId") List<Long> departmentId,
                                    @Param("fundingSourceId") List<Long> fundingSourceId,
                                 @Param("ppState") List<String> ppState,
                                 @Param("year") Integer year,
                                    Pageable pageable);


}
