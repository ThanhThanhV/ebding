package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.VendorUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VendorUserRepository extends JpaRepository<VendorUser, String>, BaseRepo<VendorUser, String> {
//    Optional<VendorUser> findByCompanyIdAndIdAndStatusNot(Long companyId, String code, int status);

    List<VendorUser> findByVendorCode(String vendorCode);

    Optional<VendorUser> findByUidAndStatus(String portalUserId, int status);
    Optional<VendorUser> findByVendorCodeAndUid(String vendorCode, String uid);
    Optional<VendorUser> findByVendorCodeAndEmail(String vendorCode, String email);

    boolean existsByCompanyIdAndEmail(Long companyId, String email);
    Optional<VendorUser> findByCompanyIdAndEmail(Long companyId, String email);
    Optional<VendorUser> findByCompanyIdAndUid(Long cid, String uid);

}
