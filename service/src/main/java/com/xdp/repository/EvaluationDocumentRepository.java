package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationDocument;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface EvaluationDocumentRepository extends BaseRepo<EvaluationDocument, String> {
    Optional<EvaluationDocument> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);

    Optional<EvaluationDocument> findByIdAndStatus(String id, int status);
    List<EvaluationDocument> findByIdInAndStatus(List<String> ids, int status);

    List<EvaluationDocument> findByGroupEvaluationAndStateIn(String id, Set<String> states);

    List<EvaluationDocument> findByEvaluationTypeAndVendorCodeInAndDoneAndStatus(String evaluationType, List<String> vendorCodes, boolean done, int status);

    List<EvaluationDocument> findByVendorCodeAndEmployeeIdAndBiddingCodeAndTypeAndStatus(String vendorCode, String employeeId, String biddingCode, String type, int status);

    List<EvaluationDocument> findByBiddingCodeAndTypeAndFinalEvaluationAndStatus(String biddingCode, String type, Boolean finalEvaluation, int status);

    List<EvaluationDocument> findByBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOffer(String biddingCode, String type, String evaluationType, int status, String reOffer);
    List<EvaluationDocument> findByBiddingCodeAndTypeAndEvaluationTypeAndFinalEvaluationAndStatus(String biddingCode, String type, String evaluationType, Boolean finalEvaluation, int status);

    Optional<EvaluationDocument> findByBiddingCodeAndTypeAndVendorCodeAndEvaluationTypeAndStatusAndFinalEvaluationAndPartCode(String biddingCode, String type, String vendorCode, String evaluationType, int status, Boolean finalEvaluation, String partCode);

    List<EvaluationDocument> findByBiddingCodeAndTypeAndStatus(String biddingCode, String type, int status);

    List<EvaluationDocument> findByBiddingCodeAndTypeAndStatusAndReOffer(String biddingCode, String type, int status, String reOffer);


    List<EvaluationDocument> findByBiddingCodeAndStateAndFinalEvaluationAndStatus(String biddingCode, String state, Boolean finalEvaluation, int status);
    List<EvaluationDocument> findByBiddingCodeAndStateNotAndFinalEvaluationAndStatus(String biddingCode, String state, Boolean finalEvaluation, int status);
    List<EvaluationDocument> findByBiddingCodeAndTypeAndDoneAndStatus(String biddingCode, String type, Boolean done, int status);
    List<EvaluationDocument> findByBiddingCodeAndStateAndEvaluationTypeAndFinalEvaluationAndStatus(String biddingCode, String state, String evaluationType, Boolean finalEvaluation, int status);
    List<EvaluationDocument> findByBiddingCodeAndStateAndEvaluationTypeAndFinalEvaluationAndVendorCodeAndStatus(String biddingCode, String state, String evaluationType, Boolean finalEvaluation, String vendorCode, int status);

    List<EvaluationDocument> findByStateAndFinalEvaluationAndStatus(String state, Boolean finalEvaluation, int status);

    List<EvaluationDocument> findByBiddingCodeAndEvaluationTypeAndVendorCodeAndTypeAndStatusOrderByEvaluationDateDesc(String biddingCode, String evaluationType, String vendorCode, String type, int status);
    List<EvaluationDocument> findByBiddingCodeAndEvaluationTypeAndTypeAndStatus(String biddingCode, String evaluationType, String type, int status);
    List<EvaluationDocument> findByBiddingCodeAndEvaluationTypeAndTypeAndStatusAndReOffer(String biddingCode, String evaluationType, String type, int status, String reOffer);
    List<EvaluationDocument> findByTypeAndDoneAndStatusAndReOffer(String type, Boolean done, int status, String reOffer);
    List<EvaluationDocument> findByGroupEvaluation(String groupEvaluation);

    List<EvaluationDocument> findByTypeAndFinalEvaluationAndStateAndStatus(String type, Boolean finalEvaluation, String state, int status);
    List<EvaluationDocument> findByTypeAndFinalEvaluationAndStateNotAndStatus(String type, Boolean finalEvaluation, String state, int status);
}
