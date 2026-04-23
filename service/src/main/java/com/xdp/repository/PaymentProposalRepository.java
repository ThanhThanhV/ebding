package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PaymentProposalModel;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface PaymentProposalRepository extends BaseRepo<PaymentProposalModel, Long> {
    @Query(value = """
    SELECT *
    FROM ebidding_service_v2.payment_proposal_request
    WHERE (
            CAST(:request_code as TEXT) IS NULL
            OR request_code LIKE '%' || :request_code || '%'
            OR supplier_name LIKE '%' || :request_code || '%'
          )
      AND (
      CAST(:create_dt_from as TEXT) IS NULL
            OR  CAST(:create_dt_to as TEXT) IS NULL
            OR (
                DATE_TRUNC('day', create_date) >= TO_DATE(:create_dt_from, 'YYYY-MM-DD')
                AND DATE_TRUNC('day', create_date) <= TO_DATE(:create_dt_to, 'YYYY-MM-DD')
            )
          )
      AND company_id = :company_id
    """, nativeQuery = true)
    List<PaymentProposalModel> findByCondition(
            @Param("company_id") Long company_id,
            @Param("request_code") String request_code,
            @Param("create_dt_from") String create_dt_from,
            @Param("create_dt_to") String create_dt_to
    );

    Optional<PaymentProposalModel> findByIdAndCompanyId(Long id, Long companyId);

    Optional<PaymentProposalModel> findByCompanyIdAndStatusAndProcessInstanceId(Long companyId, Integer status, Long processInstanceId);
}
