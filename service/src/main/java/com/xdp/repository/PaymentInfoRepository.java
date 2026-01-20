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

    @Query(value = """
    select distinct pr 
    from PaymentInfor pr 
    left join Share s 
        on s.status = 1 
        and (
            (str(pr.id) = s.refId and s.refType = 'PaymentInfor') 
            or (pr.paymentInfoCode = s.refId and s.refType = 'PaymentInfor' and :follow = 1)
        )
    where pr.companyId = :companyId
      and (
            lower(pr.paymentInfoCode) like concat('%', lower(:filter), '%') 
            or COALESCE(:filter, '#') = '#'
          )
      and (pr.vendorId in (:vendorId) or COALESCE(:vendorId, '#') = '#')
      and (pr.createBy in (:createdByIds) or COALESCE(:createdByIds, '#') = '#')
      and (pr.orderType in (:orderType) or COALESCE(:orderType, '#') = '#')
      and (
            (s.grantType = 'User' and s.grantId in (:userIds)) 
            or (s.grantType = 'Group' and s.grantId in (:groups)) 
            or (s.grantType = 'Org' and s.grantId like concat('/', :orgId, '/')) 
            or pr.createBy in (:userIds)
            or COALESCE(:full, 0) = 1
          )
      or (
            :follow = 1 
            and :invoiceCode is not null 
            and exists (
                select 1 from Invoice iv 
                where iv.paymentInforId = pr.id 
                  and iv.invoiceCode in (:invoiceCode)
            )
         )
    order by pr.createDate desc
""")
    List<PaymentInfor> search(
            @Param("companyId") Long companyId,
            @Param("filter") String filter,
            @Param("vendorId") List<String> vendorId,
            @Param("createdByIds") List<String> createdByIds,
            @Param("orderType") List<String> orderType,
            @Param("full") Integer full,
            @Param("userIds") List<String> userIds,
            @Param("groups") List<String> groups,
            @Param("follow") Integer follow,
            @Param("orgId") String orgId,
            @Param("invoiceCode") List<String> invoiceCode
    );


    List<PaymentInfor> findAllByCompanyId(Long companyId);
    boolean existsByPaymentInfoCodeAndIdNot(String paymentInforCode, Long paymentId);

}
