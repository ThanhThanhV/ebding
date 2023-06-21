package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EmailTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface EmailTemplateRepository extends BaseRepo<EmailTemplate, String> {

    @Query(value = "SELECT bd " +
            "from EmailTemplate bd " +
            "order by bd.createDate " +
            "DESC")
    List<EmailTemplate> findByType();

    List<EmailTemplate> findByStatus(Integer status);
    @Query(value = "SELECT d " +
            "from EmailTemplate d " +
            "where (d.typeMail IN :typeMail OR COALESCE(:typeMail, '#') = '#') " +
            "and ( (lower(d.templateCode)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "or ( (lower(d.title)) like concat('%', lower(:query), '%') or COALESCE(:query, '#') = '#')" +
            "and (d.channel IN :channel OR COALESCE(:channel, '#') = '#') " +
            "and (d.locale IN :locale OR COALESCE(:locale, '#') = '#') " +
            "and (d.emailGroup IN :emailGroup OR COALESCE(:emailGroup, '#') = '#') " +
            "and (d.status = :status OR COALESCE(:status, 9) = 9) " +
            "order by d.createDate desc " +
            "")
    Page filterAndFind(Set<String> typeMail, Set<String> channel,
                       Set<String> locale, Set<String> emailGroup, Integer status,String query, Pageable pageable);
}
