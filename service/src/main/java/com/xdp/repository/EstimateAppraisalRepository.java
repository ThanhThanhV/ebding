package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EstimateAppraisal;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstimateAppraisalRepository extends BaseRepo<EstimateAppraisal, String> {

    Optional<EstimateAppraisal> findByCompanyIdAndPrNumberAndStatusAndStateNot
            (Long companyId, String prNumber, int status, String state);

    List<EstimateAppraisal> findByCompanyIdAndPrNumberAndStatus(Long companyId, String prNumber, int status);

    Optional<EstimateAppraisal> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);

    List<EstimateAppraisal> findAllByCompanyIdAndPrNumberInAndStatusAndStateNot
            (Long companyId, List<String> prNumbers, int status, String state);

    @Query(value = "SELECT ea.id as id from EstimateAppraisal ea where ea.prNumber in :prNumbers and ea.status = :status")
    List<String> findAllByPrNumberInAndStatusAndStateNot(List<String> prNumbers, int status);
}
