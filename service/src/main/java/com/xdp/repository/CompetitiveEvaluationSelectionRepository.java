package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.CompetitiveEvaluationSelection;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompetitiveEvaluationSelectionRepository extends BaseRepo<CompetitiveEvaluationSelection, Long> {
    List<CompetitiveEvaluationSelection> findAllByEvaluationIdAndCompanyId(Long evaluationId, Long companyId);

    List<CompetitiveEvaluationSelection> findAllByCompanyIdAndBiddingPackageCodeAndSelectedVendorCode(Long companyId, String biddingPackageCode, String vendorCode);
    void deleteAllByEvaluationIdAndCompanyId(Long evaluationId, Long companyId);
}
