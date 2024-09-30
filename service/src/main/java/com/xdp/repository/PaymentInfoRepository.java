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
    boolean existsByVendorIdAndCompanyId(String vendorId, Long companyId);

    @Query(value = "select pr " +
            "from PaymentInfor as pr " +
            "where pr.companyId = :companyId " +
            "  and (" +
            "  (lower(pr.paymentInfoCode) like concat('%', lower(:filter), '%') or COALESCE(:filter, '#') = '#') " +
            "  ) " +
            "and (pr.vendorId in (:vendorId) or COALESCE(:vendorId, '#') = '#') " +
            "and (pr.orderType in (:orderType) or COALESCE(:orderType, '#') = '#') " +
            " order by pr.createDate desc")
    Page<PaymentInfor> search(@Param("companyId") Long companyId,
                              @Param("filter") String filter,
                              @Param("vendorId") List<String> vendorId,
                              @Param("orderType") List<String> orderType,
                              Pageable pageable);

    List<PaymentInfor> findAllByCompanyId(Long companyId);
    boolean existsByPaymentInfoCodeAndIdNot(String paymentInforCode, Long paymentId);

}
