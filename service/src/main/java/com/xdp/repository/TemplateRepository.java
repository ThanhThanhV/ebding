package com.xdp.repository;

import com.xdp.dto.TemplateDto;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Template;
import com.xdp.model.TemplateGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface TemplateRepository extends BaseRepo<Template, String> {

    @Query(value = "Select t from Template t where templateGroupId = :id")
    List<Template> getTemplateByGroupId(String id);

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
//    @Query("")
//    Page<TemplateGroup> activeTempalte(Long cid, String id);

    @Query(value = "Update Template t SET t.status = 3 where t.id = :id")
    List<Template> stopTemplateByGroupId(String id);

    @Query(value = "Update Template t SET t.status = 1 where t.id = :id")
    List<Template> activeTemplateByGroupId(String id);

//    @Query(value = "Select new package.com.xdp.TemplateDto(t.type, t.form, t.method, t.role, t.language, max(t.createDate)) " +
//            " from Template t " +
//            " where t.templateGroupId = :id " +
//            " GROUP BY t.type, t.form, t.method, t.role, t.language")
//    List<TemplateDto> getListTemplateByGroupId(String id);

}
