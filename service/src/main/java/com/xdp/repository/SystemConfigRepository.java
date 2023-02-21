package com.xdp.repository;

import camundajar.impl.scala.Int;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.SystemConfig;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface SystemConfigRepository extends BaseRepo<SystemConfig, String> {
    @Query(value = "select sc from SystemConfig sc " +
            "where sc.status=:status " +
            "and sc.companyId=:cid")
    List<SystemConfig> findByStatusAndCompanyId(Integer status, Long cid);
//    List<SystemConfig> findByStatusAndCompanyIdAndApplicationAndType(Integer status, Long cid);
}