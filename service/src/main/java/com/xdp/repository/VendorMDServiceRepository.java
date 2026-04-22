package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorMDServiceModel;
import com.xdp.model.VendorUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VendorMDServiceRepository extends JpaRepository<VendorMDServiceModel, String>, BaseRepo<VendorMDServiceModel, String> {
//    Optional<VendorUser> findByCompanyIdAndIdAndStatusNot(Long companyId, String code, int status);

    List<VendorMDServiceModel> findByCompanyId(Long companyId);

}
