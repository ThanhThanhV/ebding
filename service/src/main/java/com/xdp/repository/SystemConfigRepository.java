package com.xdp.repository;

import camundajar.impl.scala.Int;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SystemConfig;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Repository
public interface SystemConfigRepository extends BaseRepo<SystemConfig, String> {
//    @Query(value = "select sc from SystemConfig sc " +
//            "where sc.companyId=:companyId " +
//            "and sc.type = :type ")
    Optional<SystemConfig> findByCompanyIdAndType(@Param("companyId") Long companyId, @Param("type") String type);

    /** Mọi cấu hình một loại (vd SYSTEM_CONFIG: cặp công ty chủ đầu tư ↔ công ty cổng NCC). */
    List<SystemConfig> findAllByType(String type);



    Optional<SystemConfig> findByStatusAndCompanyIdAndApplicationAndTypeAndLanguage(
            @Param("status") Integer status,
            @Param("cid") Long cid,
            @Param("application") String application,
            @Param("type") String type,
            @Param("language") String language);

    @Query(value = "SELECT d " +
            "from SystemConfig d " +
            "where d.companyId = :cid " +
            "and d.status = :status " +
            "and (((lower(d.type) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "or ((lower(d.title) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#'))) " +
            "order by d.createDate desc " +
            "")
    Page filterAndFind(@Param("cid") Long cid,
                       @Param("status") Integer status,
                       @Param("letter") String letter,
                       Pageable pageable);

    Optional<SystemConfig> findByCompanyIdAndTypeAndLanguage(@Param("companyId") Long companyId,
                                                             @Param("type") String type,
                                                             @Param("language") String language);
}