package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VendorUserRepository extends JpaRepository<VendorUser, String>, BaseRepo<VendorUser, String> {
//    Optional<VendorUser> findByCompanyIdAndIdAndStatusNot(Long companyId, String code, int status);
}
