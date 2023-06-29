package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationDocument;
import org.camunda.feel.syntaxtree.In;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface EvaluationDocumentRepository extends BaseRepo<EvaluationDocument, String> {
    Optional<EvaluationDocument> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);

    Optional<EvaluationDocument> findByIdAndStatusAndActive(String id, int status, Boolean active);
    Optional<EvaluationDocument> findByIdAndStatus(String id, int status);

    List<EvaluationDocument> findByIdInAndStatusAndActive(List<String> ids, int status, Boolean active);

    List<EvaluationDocument> findByGroupEvaluationAndActiveAndStateIn(String id, Boolean active, Set<String> states);

    List<EvaluationDocument> findByEvaluationTypeAndVendorCodeInAndDoneAndStatusAndActive(String evaluationType, List<String> vendorCodes, boolean done, int status, Boolean active);

    List<EvaluationDocument> findByVendorCodeAndEmployeeIdAndBiddingCodeAndTypeAndActiveAndStatus(String vendorCode, String employeeId, String biddingCode, String type, Boolean active, int status);
    List<EvaluationDocument> findByVendorCodeAndEmployeeIdAndBiddingCodeAndTypeAndTaskAndStatus(String vendorCode, String employeeId, String biddingCode, String type, Integer task, int status);

    List<EvaluationDocument> findByBiddingCodeAndTypeAndFinalEvaluationAndStatusAndActive(String biddingCode, String type, Boolean finalEvaluation, int status, Boolean active);

    List<EvaluationDocument> findByBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndActive(String biddingCode, String type, String evaluationType, int status, String reOffer, Boolean active);
    List<EvaluationDocument> findByBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndTask(String biddingCode, String type, String evaluationType, int status, String reOffer, Integer task);

    List<EvaluationDocument> findByBiddingCodeAndTypeAndEvaluationTypeAndFinalEvaluationAndStatusAndActive(String biddingCode, String type, String evaluationType, Boolean finalEvaluation, int status, Boolean active);
    List<EvaluationDocument> findByBiddingCodeAndTypeAndEvaluationTypeAndFinalEvaluationAndStatusAndVersionBidding(String biddingCode, String type, String evaluationType, Boolean finalEvaluation, int status, String versionBidding);

    Optional<EvaluationDocument> findByBiddingCodeAndTypeAndVendorCodeAndEvaluationTypeAndStatusAndFinalEvaluationAndPartCodeAndActive(String biddingCode, String type, String vendorCode, String evaluationType, int status, Boolean finalEvaluation, String partCode, Boolean active);
    Optional<EvaluationDocument> findByBiddingCodeAndTypeAndVendorCodeAndEvaluationTypeAndStatusAndFinalEvaluationAndPartCodeAndVersionBidding(String biddingCode, String type, String vendorCode, String evaluationType, int status, Boolean finalEvaluation, String partCode, String versionBidding);

    List<EvaluationDocument> findByBiddingCodeAndStatusAndActive(String biddingCode, int status, Boolean active);

    List<EvaluationDocument> findByBiddingCodeAndTypeAndStatusAndVendorCodeAndEmployeeIdAndEvaluationTypeAndFinalEvaluationAndActive(String biddingCode, String type, int status, String vendorCode, String employeeId, String evaluationType, Boolean finalEvaluation, Boolean active);

    List<EvaluationDocument> findByBiddingCodeAndFinalEvaluationAndActive(String biddingCode, Boolean finalEvaluation, Boolean active);

    List<EvaluationDocument> findByBiddingCodeAndTypeAndStatusAndEvaluationTypeAndActive(String biddingCode, String type, int status, String evaluationType, Boolean active);
    List<EvaluationDocument> findByBiddingCodeAndTypeAndStatusAndEvaluationTypeAndReOfferAndActive(String biddingCode, String type, int status, String evaluationType, String reOffer, Boolean active);

    List<EvaluationDocument> findByBiddingCodeAndStateAndFinalEvaluationAndStatusAndActive(String biddingCode, String state, Boolean finalEvaluation, int status, Boolean active);

    List<EvaluationDocument> findByBiddingCodeAndStateNotAndFinalEvaluationAndStatusAndActive(String biddingCode, String state, Boolean finalEvaluation, int status, Boolean active);

    List<EvaluationDocument> findByBiddingCodeAndTypeAndDoneAndStatusAndActive(String biddingCode, String type, Boolean done, int status, Boolean active);

    List<EvaluationDocument> findByBiddingCodeAndStateAndEvaluationTypeAndFinalEvaluationAndStatusAndActive(String biddingCode, String state, String evaluationType, Boolean finalEvaluation, int status, Boolean active);
    List<EvaluationDocument> findByBiddingCodeAndStateAndTypeAndFinalEvaluationAndStatusAndActive(String biddingCode, String state, String type, Boolean finalEvaluation, int status, Boolean active);

    List<EvaluationDocument> findByBiddingCodeAndStateAndEvaluationTypeAndFinalEvaluationAndVendorCodeAndStatus(String biddingCode, String state, String evaluationType, Boolean finalEvaluation, String vendorCode, int status);

    List<EvaluationDocument> findByStateAndFinalEvaluationAndStatusAndActive(String state, Boolean finalEvaluation, int status, Boolean active);

    List<EvaluationDocument> findByBiddingCodeAndEvaluationTypeAndVendorCodeAndTypeAndStatusAndActiveOrderByEvaluationDateDesc(String biddingCode, String evaluationType, String vendorCode, String type, int status, Boolean active);

    List<EvaluationDocument> findByBiddingCodeAndEvaluationTypeAndTypeAndStatus(String biddingCode, String evaluationType, String type, int status);

    List<EvaluationDocument> findByBiddingCodeAndEvaluationTypeAndTypeAndStatusAndReOfferAndActive(String biddingCode, String evaluationType, String type, int status, String reOffer, Boolean active);

    List<EvaluationDocument> findByTypeAndDoneAndStatusAndReOfferAndActive(String type, Boolean done, int status, String reOffer, Boolean active);

    List<EvaluationDocument> findByGroupEvaluationAndActive(String groupEvaluation, Boolean active);

    List<EvaluationDocument> findByTypeAndFinalEvaluationAndStateAndStatusAndActive(String type, Boolean finalEvaluation, String state, int status, Boolean active);
    List<EvaluationDocument> findByTypeAndFinalEvaluationAndStateIsNotNullAndStatusAndActive(String type, Boolean finalEvaluation, int status, Boolean active);

    List<EvaluationDocument> findByTypeAndFinalEvaluationAndStateNotAndStatusAndActive(String type, Boolean finalEvaluation, String state, int status, Boolean active);

    List<EvaluationDocument> findByBiddingCodeAndTypeAndStatusAndReOfferAndActive(String biddingCode, String type, int status, String reOffer, Boolean active);
}
