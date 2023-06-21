package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Template;
import com.xdp.model.TemplateGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface TemplateGroupRepository extends BaseRepo<TemplateGroup, String> {

    @Query(value = "select tg " +
            "from TemplateGroup tg " +
            "where tg.companyId = :cid " +
            "and ((lower(tg.code) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
            "         or (lower(tg.description) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "and (tg.functionGroup in :function or COALESCE(:function, '#') = '#') " +
            "and (tg.type in :type or COALESCE(:type, '#') = '#') " +
            "and (tg.status = :status or COALESCE(:status, 0) = 0) " +
            "order by tg.status asc, tg.createDate desc ")
    Page<TemplateGroup> findByCompanyIdAndLetter(Long cid, String letter, Integer status, Set<String> function, Set<String> type, Pageable pageable);

    Optional<TemplateGroup> findByCompanyIdAndCodeAndStatusIn(Long companyId, String code, Set<Integer> status);

    Optional<TemplateGroup> findByCompanyIdAndFunctionGroupAndTypeAndStatusIn(Long companyId, String functionGroup, String type , Set<Integer> status);
    Optional<TemplateGroup> findByCompanyIdAndFunctionGroupAndTypeAndCodeAndStatusIn(Long companyId, String functionGroup, String type, String code, Set<Integer> status);

}
