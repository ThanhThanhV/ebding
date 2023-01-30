package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationForm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Date;
import java.util.List;

public interface EvaluationFormRepository extends JpaRepository<EvaluationForm, String>, BaseRepo<EvaluationForm, String> {
    @Query(value = "SELECT d " +
            "from EvaluationForm d " +
            "where ((lower(d.name) like concat ('%', lower(:letter), '%') or COALESCE(:letter, '#') = '#')) " +
            "and ((d.createDate BETWEEN :start AND :end)) " +
            "and (:biddingCode IS NULL OR d.biddingCode IN :biddingCode) " +
            "and (:users IS NULL OR d.createBy IN :users) " +
            "and (:state IS NULL OR d.state IN :state) " +
            "order by d.createDate desc " +
            "")
    Page filterAndFind(String letter, Date start, Date end, List<String> biddingCode,
                       List<String> users, List<String> state,Pageable pageable);
}
