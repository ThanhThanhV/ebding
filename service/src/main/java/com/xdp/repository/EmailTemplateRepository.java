package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.BiddingDocument;
import com.xdp.model.EmailTemplate;
import org.camunda.feel.syntaxtree.In;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailTemplateRepository extends BaseRepo<EmailTemplate, String> {

    @Query(value = "SELECT bd " +
            "from EmailTemplate bd " +
            "order by bd.createDate " +
            "DESC")
    List<EmailTemplate> findByType();

    List<EmailTemplate> findByStatus(Integer status);
}
