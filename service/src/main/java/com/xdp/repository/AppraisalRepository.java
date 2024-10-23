package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.Appraisal;
import com.xdp.model.AppraisalContent;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface AppraisalRepository extends BaseRepo<Appraisal, Long> {
    Appraisal findByCompanyIdAndIdAndStatus(Long companyId, Long id, Integer status);

    List<Appraisal> findByCompanyIdAndStatus(Long companyId, Integer status);
}
