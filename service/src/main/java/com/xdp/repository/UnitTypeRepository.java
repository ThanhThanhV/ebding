package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.CurrencyModel;
import com.xdp.model.ERPTermModel;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UnitTypeRepository extends JpaRepository<CurrencyModel, String> {
//    Optional<VendorUser> findByCompanyIdAndIdAndStatusNot(Long companyId, String code, int status);
@Query(value = """
    select
    	ct.*
    from
    	md_service.unit_type ut
    join md_service.unit ct on
    	ut.code = ct.type
    	and ut.is_currency = true
    where ct.company_id = :companyId
""", nativeQuery = true)
    List<CurrencyModel> findAllBy(@Param("companyId") Long companyId);

}
