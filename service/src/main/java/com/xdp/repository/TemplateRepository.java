package com.xdp.repository;

import com.xdp.dto.TemplateDto;
import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Template;
import com.xdp.model.TemplateGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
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
            "and (lower(t.name) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#') " +
//            "and (t.biddingType = :biddingType or COALESCE(:biddingType, '#') = '#') " +
//            "and (t.evaluateTechMethod = :evaluateTechMethod or COALESCE(:evaluateTechMethod, '#') = '#') " +
//            "and (t.evaluateFinanceMethod = :evaluateFinanceMethod or COALESCE(:evaluateFinanceMethod, '#') = '#') " +
            "and ((t.startDate BETWEEN :start AND :end))" +
            "order by t.createDate desc")
    List<Template> getTemplateByGroupId(String id, Set<String> type, Set<String> form, Set<String> method,
                                        String role, String language, String letter,
//                                        String biddingType, String evaluateTechMethod, String evaluateFinanceMethod,
                                        Instant start, Instant end);

    @Query(value = "Select t from Template t where " +
            "t.type = :type " +
            "and t.form = :form " +
            "and t.method = :method " +
            "and t.role = :role " +
            "and t.language = :language " +
            "and t.templateGroupId = :templateGroupId " +
            "and t.biddingType = :biddingType " +
            "and t.evaluateTechMethod = :evaluateTechMethod " +
            "and t.evaluateFinanceMethod = :evaluateFinanceMethod " +
            "and t.status = 2")
    Optional<Template> checkStatusTemplate(String type, String form, String method,
                                           String biddingType, String evaluateTechMethod, String evaluateFinanceMethod,
                                           String role, String language, String templateGroupId);

    @Query(value = "Select t from Template t where " +
            "t.type = :type " +
            "and (t.form = :form OR COALESCE(:form, '#') = '#')" +
            "and t.method = :method " +
            "and (t.role = :role OR COALESCE(:role, '#') = '#')" +
            "and t.language = :language " +
            "and t.templateGroupId = :templateGroupId " +
            "and t.startDate = :time " +
            "and (t.biddingType = :biddingType OR COALESCE(:evaluateTechMethod, '#') = '#')" +
            "and (t.evaluateTechMethod = :evaluateTechMethod OR COALESCE(:evaluateTechMethod, '#') = '#')" +
            "and (t.evaluateFinanceMethod = :evaluateFinanceMethod OR COALESCE(:evaluateTechMethod, '#') = '#')" +
            "and (t.id <> :id or COALESCE(:id, '#') = '#') ")
    Optional<Template> checkDateOfTemplate(String type, String form, String method,
                                           String role, String biddingType, String evaluateTechMethod, String evaluateFinanceMethod,
                                           String language, String templateGroupId, Instant time, String id );

    @Query(value = "Select distinct t, g.code as groupCode, g.functionGroup as groupFunc, g.type as groupType " +
            "from Template t join TemplateGroup g on g.id = t.templateGroupId where " +
            " t.companyId = :companyId " +
            " and (g.code in :groupCode or COALESCE(:groupCode, '#') = '#') " +
            " and (g.functionGroup in :groupFunc or COALESCE(:groupFunc, '#') = '#') " +
            " and (g.type in :groupType or COALESCE(:groupType, '#') = '#') " +
            " and (t.type in :templeType or COALESCE(:templeType, '#') = '#') " +
            " and (t.form in :templeForm or COALESCE(:templeForm, '#') = '#') " +
            " and (t.method in :templeMethod or COALESCE(:templeMethod, '#') = '#') " +
            " and (t.role in :templeRole or COALESCE(:templeRole, '#') = '#') " +
            " and (t.language in :templeLanguage or COALESCE(:templeLanguage, '#') = '#') " +
            " and (t.startDate >= :startDate or COALESCE(:startDate, '1970-01-01 17:01:14.0000000') = '1970-01-01 17:01:14.0000000') " +
            " and t.status = :status and g.status=1")
    List<Template> getByConditions(Long companyId, Integer status, String groupCode, String groupFunc, String groupType,
                                   String templeType, String templeForm, String templeMethod, String templeRole,
                                   String templeLanguage, Instant startDate);
}
