package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.AdjustInvitationDocumentItem;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdjustInvitationDocumentItemRepository extends BaseRepo<AdjustInvitationDocumentItem, String> {
    @Query(value = "select aidi.id " +
            "from AdjustInvitationDocumentItem aidi " +
            "where aidi.adjustInvitationDocumentId = :id " +
            "and aidi.companyId = :cid " +
            "and aidi.status = 1")
    List<String> getAllIdsByAdjustInvitationDocumentId(Long cid, String id);

    List<AdjustInvitationDocumentItem> findByCompanyIdAndAdjustInvitationDocumentIdAndStatus(
            Long cid, String adjustInvitationDocumentId, int status);


}
