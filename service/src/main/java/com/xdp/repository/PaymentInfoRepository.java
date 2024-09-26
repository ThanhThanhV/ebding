package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.PaymentInfor;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentInfoRepository extends BaseRepo<PaymentInfor, Long> {

    boolean existsByPaymentInfoCodeAndCompanyId(String paymentInforCode, Long companyId);

    @Query(value = "select pr " +
            "from PaymentInfor as pr " +
            "where pr.companyId = :companyId " +
            "  and (" +
            "  (lower(pr.paymentInfoCode) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
            "  ) " +
            " order by pr.createDate desc")
    Page<PaymentInfor> search(@Param("companyId") Long companyId,
                         @Param("filter") String filter,
                         Pageable pageable);

    List<PaymentInfor> findAllByCompanyId(Long companyId);
}
