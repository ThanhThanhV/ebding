package com.xdp.repository;

import com.xdp.lib.repo.BaseRepo;
import com.xdp.model.EvaluationDocument;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface EvaluationDocumentRepository extends BaseRepo<EvaluationDocument, String> {

    Optional<EvaluationDocument> findByCompanyIdAndIdAndStatusAndActive(Long companyId, String id, int status, Boolean active);

    Optional<EvaluationDocument> findByCompanyIdAndIdAndStatus(Long companyId, String id, int status);

    List<EvaluationDocument> findByCompanyIdAndIdInAndStatusAndActive(Long companyId, List<Long> ids, int status, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndGroupEvaluationAndActiveAndStateIn(Long companyId, String id, Boolean active, Set<String> states);

    List<EvaluationDocument> findByCompanyIdAndEvaluationTypeAndVendorCodeInAndDoneAndStatusAndActive(Long companyId, String evaluationType, List<String> vendorCodes, boolean done, int status, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndVendorCodeAndEmployeeIdAndBiddingCodeAndTypeAndActiveAndStatus(Long companyId, String vendorCode, String employeeId, String biddingCode, String type, Boolean active, int status);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndFinalEvaluationAndStatusAndActive(Long companyId, String biddingCode, String type, Boolean finalEvaluation, int status, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndActive(Long companyId, String biddingCode, String type, String evaluationType, int status, String reOffer, Boolean active);
    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndActiveAndEmployeeId(Long companyId, String biddingCode, String type, String evaluationType, int status, String reOffer, Boolean active, String employeeId);
    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndActiveAndFinalEvaluation(Long companyId, String biddingCode, String type, String evaluationType, int status, String reOffer, Boolean active, Boolean finalEvaluation);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndTask(Long companyId, String biddingCode, String type, String evaluationType, int status, String reOffer, Integer task);
    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndTaskAndEmployeeId(Long companyId, String biddingCode, String type, String evaluationType, int status, String reOffer, Integer task, String employeeId);
    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndStatusAndReOfferAndTaskAndFinalEvaluation(Long companyId, String biddingCode, String type, String evaluationType, int status, String reOffer, Integer task, Boolean finalEvaluation);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndFinalEvaluationAndStatusAndActive(Long companyId, String biddingCode, String type, String evaluationType, Boolean finalEvaluation, int status, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndEvaluationTypeAndFinalEvaluationAndStatusAndVersionBidding(Long companyId, String biddingCode, String type, String evaluationType, Boolean finalEvaluation, int status, String versionBidding);

    Optional<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndVendorCodeAndEvaluationTypeAndStatusAndFinalEvaluationAndPartCodeAndActive(Long companyId, String biddingCode, String type, String vendorCode, String evaluationType, int status, Boolean finalEvaluation, String partCode, Boolean active);

    Optional<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndVendorCodeAndEvaluationTypeAndStatusAndFinalEvaluationAndPartCodeAndVersionBidding(Long companyId, String biddingCode, String type, String vendorCode, String evaluationType, int status, Boolean finalEvaluation, String partCode, String versionBidding);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndStatusAndActive(Long companyId, String biddingCode, int status, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndStatusAndVendorCodeAndEmployeeIdAndEvaluationTypeAndFinalEvaluationAndActive(Long companyId, String biddingCode, String type, int status, String vendorCode, String employeeId, String evaluationType, Boolean finalEvaluation, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndFinalEvaluationAndActive(Long companyId, String biddingCode, Boolean finalEvaluation, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndStatusAndEvaluationTypeAndActive(Long companyId, String biddingCode, String type, int status, String evaluationType, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndStateAndFinalEvaluationAndStatusAndActive(Long companyId, String biddingCode, String state, Boolean finalEvaluation, int status, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndStateNotAndFinalEvaluationAndStatusAndActive(Long companyId, String biddingCode, String state, Boolean finalEvaluation, int status, Boolean active);
    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndStateNotAndFinalEvaluationAndStatusAndActiveAndType(Long companyId, String biddingCode, String state, Boolean finalEvaluation, int status, Boolean active, String type);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndDoneAndStatusAndActiveAndFinalEvaluation(Long companyId, String biddingCode, String type, Boolean done, int status, Boolean active, Boolean finalEvaluation);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndStateAndEvaluationTypeAndFinalEvaluationAndStatusAndActive(Long companyId, String biddingCode, String state, String evaluationType, Boolean finalEvaluation, int status, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndStateAndTypeAndFinalEvaluationAndStatusAndActive(Long companyId, String biddingCode, String state, String type, Boolean finalEvaluation, int status, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndStateAndFinalEvaluationAndStatusAndActive(Long companyId, String state, Boolean finalEvaluation, int status, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndEvaluationTypeAndVendorCodeAndStatusAndActiveOrderByEvaluationDateDesc(Long companyId, String biddingCode, String evaluationType, String vendorCode, int status, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndEvaluationTypeAndTypeAndStatusAndReOfferAndActive(Long companyId, String biddingCode, String evaluationType, String type, int status, String reOffer, Boolean active);
    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndEvaluationTypeContainsAndTypeAndStatusAndReOfferAndActiveAndFinalEvaluation(Long companyId, String biddingCode, String evaluationType, String type, int status, String reOffer, Boolean active, Boolean finalEvaluation);
    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndEvaluationTypeContainsAndTypeAndStatusAndReOfferAndActive(Long companyId, String biddingCode, String evaluationType, String type, int status, String reOffer, Boolean active);
    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndEvaluationTypeAndTypeAndStatusAndReOfferAndActiveAndEmployeeId(Long companyId, String biddingCode, String evaluationType, String type, int status, String reOffer, Boolean active, String employeeId);

    List<EvaluationDocument> findByCompanyIdAndTypeAndDoneAndStatusAndReOfferAndActive(Long companyId, String type, Boolean done, int status, String reOffer, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndGroupEvaluationAndActive(Long companyId, String groupEvaluation, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndTypeAndFinalEvaluationAndStateIsNotNullAndStatusAndActive(Long companyId, String type, Boolean finalEvaluation, int status, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndStatusAndReOfferAndActiveAndFinalEvaluation(Long companyId, String biddingCode, String type, int status, String reOffer, Boolean active, Boolean finalEvaluation);
    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndStatusAndReOfferAndActiveAndEmployeeId(Long companyId, String biddingCode, String type, int status, String reOffer, Boolean active
            , String employeeId
    );

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndTypeAndStatusAndReOfferAndActive(Long companyId, String biddingCode, String type, int status, String reOffer, Boolean active);

    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndType(Long cid, String biddingPackageCode, String type);
    List<EvaluationDocument> findByCompanyIdAndBiddingCodeAndStatus(Long cid, String biddingPackageCode, Integer status);
}
