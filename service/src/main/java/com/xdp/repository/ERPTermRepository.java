package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ERPTermModel;
import com.xdp.model.VendorMDServiceModel;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ERPTermRepository extends JpaRepository<ERPTermModel, String>, BaseRepo<ERPTermModel, String> {
//    Optional<VendorUser> findByCompanyIdAndIdAndStatusNot(Long companyId, String code, int status);
@Query(value = """
    SELECT *
    FROM md_service.erp_term WHERE company_id = :companyId
""", nativeQuery = true)
    List<ERPTermModel> findByCompanyId(@Param("companyId") Long companyId);

}
