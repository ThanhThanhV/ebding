package com.xdp.repository;

import camundajar.impl.scala.Int;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SystemConfig;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface SystemConfigRepository extends BaseRepo<SystemConfig, String> {
    @Query(value = "select sc from SystemConfig sc " +
            "where sc.status=:status " +
            "and sc.type = :type " +
            "and sc.companyId=:cid")
    List<SystemConfig> findByStatusAndCompanyId(Integer status, Long cid, String type);

    Optional<SystemConfig> findByStatusAndCompanyIdAndApplicationAndTypeAndLanguage(Integer status, Long cid, String application, String code, String language);

    @Query(value = "SELECT d " +
            "from SystemConfig d " +
            "where companyId = :cid " +
            "and status = :status " +
            "and (((lower(d.type) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
                "or ((lower(d.title) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#'))) " +
            "order by d.createDate desc " +
            "")
    Page filterAndFind(Long cid, Integer status, String letter, Pageable pageable);
}