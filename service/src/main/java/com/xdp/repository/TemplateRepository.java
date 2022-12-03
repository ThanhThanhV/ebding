package com.xdp.repository;

import com.xdp.dto.TemplateDto;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Template;
import com.xdp.model.TemplateGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface TemplateRepository extends BaseRepo<Template, String> {

    @Query(value = "Select t from Template t " +
            "where t.templateGroupId = :id " +
            "and (t.type in :type or COALESCE(:type, '#') = '#') " +
            "and (t.form in :form or COALESCE(:form, '#') = '#') " +
            "and (t.method in :method or COALESCE(:method, '#') = '#') " +
            "and (t.role = :role or COALESCE(:role, '#') = '#') " +
            "and (t.language = :language or COALESCE(:language, '#') = '#') " +
            "and ((t.startDate BETWEEN :start AND :end))" +
            "order by t.createDate desc")
    List<Template> getTemplateByGroupId(String id, Set<String> type, Set<String> form, Set<String> method,
                                        String role, String language, Date start, Date end);

    @Query(value = "Select t from Template t where " +
            "t.type = :type " +
            "and t.form = :form " +
            "and t.method = :method " +
            "and t.role = :role " +
            "and t.language = :language " +
            "and t.templateGroupId = :templateGroupId " +
            "and t.status = 2")
    Optional<Template> checkStatusTemplate(String type, String form, String method,
                                           String role, String language, String templateGroupId);

    @Query(value = "Select t from Template t where " +
            "t.type = :type " +
            "and t.form = :form " +
            "and t.method = :method " +
            "and t.role = :role " +
            "and t.language = :language " +
            "and t.templateGroupId = :templateGroupId " +
            "and t.startDate = :time " +
            "and (id <> :id or COALESCE(:id, '#') = '#') ")
    Optional<Template> checkDateOfTemplate(String type, String form, String method,
                                           String role, String language, String templateGroupId, Date time, String id );
}
