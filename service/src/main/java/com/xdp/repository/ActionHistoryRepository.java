package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ActionHistory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActionHistoryRepository extends BaseRepo<ActionHistory, String> {
    Optional<ActionHistory> findByTypeAndRefTypeAndRefIdAndContentTypeAndContentId(
            String type, String refType, String refId, String contentType, String contentId);
    Optional<ActionHistory> findByTypeAndRefTypeAndRefIdAndContentType(
            String type, String refType, String refId, String contentType);

    List<ActionHistory> findByTypeAndRefTypeAndRefIdInAndContentTypeAndContentIdAndSource(
            String type, String refType, List<String> refIds, String contentType, String contentId, String source);
}
