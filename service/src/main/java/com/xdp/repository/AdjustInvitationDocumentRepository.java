package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.AdjustInvitationDocument;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdjustInvitationDocumentRepository extends BaseRepo<AdjustInvitationDocument, Long> {
    List<AdjustInvitationDocument> findByCompanyIdAndBiddingPackageCodeAndStatus(Long cid, String biddingPackageCode, int status);

    Optional<AdjustInvitationDocument> findByUuid(String uuid);

    Optional<AdjustInvitationDocument> findByCompanyIdAndStatusAndProcessInstanceId(Long cid, Integer status, Long pid);
}
