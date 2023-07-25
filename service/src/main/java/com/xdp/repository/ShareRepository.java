package com.xdp.repository;

import camundajar.impl.scala.Int;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Share;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ShareRepository extends BaseRepo<Share, String> {
    Optional<Share> findByCompanyIdAndRefTypeAndRefIdAndGrantTypeAndGrantIdAndStatus(
            Long companyId, String refType, String refId, String grantType, String grantId, Integer status);
}
