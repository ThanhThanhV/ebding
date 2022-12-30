package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Document;
import com.xdp.model.PurchaseRequisition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;


@Repository
public interface DocumentRepository extends JpaRepository<Document, String>, BaseRepo<Document, String> {
    Page<Document> findByRefTypeAndRefIdAndStatus(String refType, String refId, Integer status, Pageable pageable);
    List<Document> findByRefTypeAndRefIdAndContentType(String refType, String refId, String contentType);
    List<Document> findByRefTypeAndRefIdAndIdIn(String refType, String refId, List<String> ids);
}