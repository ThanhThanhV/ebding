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

    List<EvaluationDocument> findByVendorCodeAndEmployeeIdAndBiddingCodeAndTypeAndStatus(String vendorCode, String employeeId, String biddingCode, String type, int status);
    List<EvaluationDocument> findByBiddingCodeAndTypeAndFinalEvaluationAndStatus(String biddingCode, String type, Boolean finalEvaluation, int status);

    List<EvaluationDocument> findByEmployeeIdAndBiddingCodeAndTypeAndStatus(String employeeId, String biddingCode, String type, int status);

    List<EvaluationDocument> findByBiddingCodeAndStatus(String biddingCode, int status);

    List<EvaluationDocument> findByBiddingCodeAndEvaluationTypeAndVendorCodeAndTypeAndStatus(String biddingCode, String evaluationType, String vendorCode, String type, int status);
}
