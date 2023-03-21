package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationDocument;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvaluationDocumentRepository extends BaseRepo<EvaluationDocument, String> {
    Optional<EvaluationDocument> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);
    Optional<EvaluationDocument> findByIdAndStatus(String id, int status);
    List<EvaluationDocument> findByVendorCodeAndEmployeeIdAndBiddingCodeAndStatus(String vendorCode, String employeeId, String biddingCode, int status);
    List<EvaluationDocument> findByBiddingCodeAndStatus(String biddingCode, int status);
}
