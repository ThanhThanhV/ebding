package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BookingRoom;
import com.xdp.model.NoticeConfig;
import org.aspectj.weaver.ast.Not;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface NoticeConfigRepository extends BaseRepo<NoticeConfig, String> {
    @Query(value = "select nc from NoticeConfig nc where nc.companyId = :companyId")
    List<NoticeConfig> filter(Long companyId);

    boolean existsByCompanyIdAndConditionAndStatus(Long companyId, String condition, Integer status);
    boolean existsByCompanyIdAndConditionAndCodeAndStatus(Long companyId, String condition, String code, Integer status);
    boolean existsByCompanyIdAndConditionAndStateAndStatus(Long companyId, String condition, String state, Integer status);
}
