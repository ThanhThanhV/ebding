package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.ActionHistory;
import com.xdp.model.HandleSituationVendor;
import org.springframework.data.jpa.repository.Query;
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

    @Query(value = "select hsv from  ActionHistory hsv " +
            "where hsv.type = :type " +
            "and hsv.refType = :refType " +
            "and hsv.refId = :refId " +
            "and (hsv.contentId = :contentId OR COALESCE(:contentId, '#') = '#') " +
            "and hsv.contentType = :contentType ")
    Optional<ActionHistory> findVendor(String type, String refType, String refId, String contentId , String contentType);

    @Query(value =  "select SUM(hsv.count) from ActionHistory hsv " +
            "where hsv.type = :type " +
            "and hsv.refType = :refType " +
            "and hsv.refId = :refId " +
            "and hsv.contentType = :contentType ")
    Integer countView(String type, String refType, String refId, String contentType);
    @Query(value = "select hsv from  ActionHistory hsv " +
            "where (hsv.type = :type OR COALESCE(:type, '#') = '#') " +
            "and (hsv.refType = :refType OR COALESCE(:refType, '#') = '#') " +
            "and (hsv.refId = :refId OR COALESCE(:refType, '#') = '#') " +
            "and (hsv.contentType = :contentType OR COALESCE(:refType, '#') = '#') ")
    List<ActionHistory> findAction(String type, String refType, String refId, String contentType);

    @Query(value = "select sum(hsv.count) from ActionHistory hsv " +
    "where hsv.refId = :refId " +
    "group by hsv.refId ")
    Integer sumview(String refId);
}
