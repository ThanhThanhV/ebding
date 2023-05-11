package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.AdjustInvitationDocument;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdjustInvitationDocumentRepository extends BaseRepo<AdjustInvitationDocument, String> {
    List<AdjustInvitationDocument> findByCompanyIdAndBiddingPackageCodeAndStatus(Long cid, String biddingPackageCode, int status);
}
