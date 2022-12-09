package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.History;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface HistoryRepository extends JpaRepository<History, String>, BaseRepo<History, String> {
    Page<History> findByRefTypeAndRefId(String refType, String refId, Pageable pageable);
}