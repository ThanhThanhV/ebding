package com.xdp.service;


import com.xdp.cache.service.RedisCacheManager;
import com.xdp.command.*;
import com.xdp.dto.*;

import com.xdp.lib.tenant.TenantNotFoundException;
import com.xdp.model.BiddingPackageVendor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MobileService extends BasePortalService  {
    private final TenderNoticeService tenderNoticeService;
    private final SingleContractService singleContractService;
    private final PurchaseRequisitionService purchaseRequisitionService;
    private final BiddingPackageService biddingPackageService;
    private final BiddingPackageItemService biddingPackageItemService;
    private final BiddingPackageVendorService biddingPackageVendorService;
    private final EvaluationDocumentService evaluationDocumentService;
    private final DocumentService documentService;
    private final VendorUserService vendorUserService;
    private final CheckListService checkListService;

    public MobileService(RedisCacheManager _redisCacheManager,
                         TenderNoticeService tenderNoticeService, SingleContractService singleContractService, PurchaseRequisitionService purchaseRequisitionService, BiddingPackageService biddingPackageService, BiddingPackageItemService biddingPackageItemService, BiddingPackageVendorService biddingPackageVendorService, EvaluationDocumentService evaluationDocumentService, DocumentService documentService, VendorUserService vendorUserService, CheckListService checkListService) {
        super(_redisCacheManager);
        this.tenderNoticeService = tenderNoticeService;
        this.singleContractService = singleContractService;
        this.purchaseRequisitionService = purchaseRequisitionService;
        this.biddingPackageService = biddingPackageService;
        this.biddingPackageItemService = biddingPackageItemService;
        this.biddingPackageVendorService = biddingPackageVendorService;
        this.evaluationDocumentService = evaluationDocumentService;
        this.documentService = documentService;
        this.vendorUserService = vendorUserService;
        this.checkListService = checkListService;
    }

    public Page filterTenderNotice(Long cid, String uid, FilterTenderNoticeDto filter, String letter, Pageable pageable) {
        return tenderNoticeService.filterTenderNotice(cid, uid, filter, letter, pageable);
    }

    public TenderNoticeListDto tenderNoticeGetById(Long cid, String uid, String id) {
        return tenderNoticeService.getById(cid, uid, id);
    }

    public Page findAllSingleContract(Long cid, String uid, SingleContractFilterCommand command, Pageable pageable) {
        return singleContractService.findAll(cid, uid, command, pageable);
    }

    public Page<PurchaseRequisitionDto> filterPR(Long companyId, String uid, String query, List<String> priority, List<String> requesterUnit,
                                                 List<String> prType, List<String> requester, List<String> state, String from, String to,
                                                 List<String> costEstimateProcessing,
                                                 List<String> buyerCodes,
                                                 Pageable pageable) throws ParseException {
        return purchaseRequisitionService.filter(companyId, uid, query, priority,
                requesterUnit, prType, requester, state, from, to, costEstimateProcessing, buyerCodes, pageable);
    }

    public PurchaseRequisitionDto findOnePR(Long companyId, String userId, String id) {
        return purchaseRequisitionService.findOne(companyId, userId, id);
    }

    @Transactional(readOnly = true)
    public Page<BiddingPackageDto> filterBP(Long companyId, String userId, String query, List<String> state, List<String> partState,
                                            List<String> code, List<String> biddingType, List<String> vendorSelectionMethod,
                                            List<String> contractType, List<String> biddingPackageType, List<String> prNumbers,
                                            List<String> buyerCodes,
                                            Integer canceled, Integer canCancel, Boolean canCreateDocumentary,Boolean hasPrOverPriceCeiling,
                                            Instant closeTimeStart,
                                            Instant closeTimeEnd,
                                            Integer sortRecord,
                                            Pageable pageable) throws TenantNotFoundException {
        return biddingPackageService.filter(companyId, userId, query, state, partState, code, biddingType,
                vendorSelectionMethod, contractType, biddingPackageType, prNumbers, canceled, canCancel,
                canCreateDocumentary,hasPrOverPriceCeiling, closeTimeStart, closeTimeEnd, sortRecord, buyerCodes,
                null,
                pageable);
    }

    @Transactional(readOnly = true)
    public BiddingPackageDto findOneDetailBP(Long companyId, String code, String props) {
        return biddingPackageService.findOneDetail(companyId, code, props);
    }

    @Transactional(readOnly = true)
    public Page<BpBdInterface> filterGeneralBiddingPackageBP(Long companyId, String userId, BpGeneralCriteria criteria,
                                                             Pageable pageable) {
        return biddingPackageService.filterGeneralBiddingPackage(companyId, userId, criteria, pageable);
    }

    public Page<BiddingPackageItemDto> findByBiddingPackage(Long companyId, String code, Pageable pageable) {
        return biddingPackageItemService.findByBiddingPackage(companyId, code, pageable);
    }

    public Page<DocumentDto> filterSignedByRefBP(String refType, String refId, String contentType, String contentId, Pageable pageable) {
        return documentService.filterSignedByRef(refType, refId, contentType, contentId, pageable);
    }

    public Page<DocumentDto> filterByRefBP(Long cid, String uid, String refType, String refId, String createBy, Pageable pageable) {
        return documentService.filterByRef(cid, uid, refType, refId, createBy, pageable);
    }

    public Page<BiddingPackageVendorDto> findByBiddingPackageBP(Long cid, String biddingPackageCode, List<String> state,
                                                                String toTime, String statusEvaluation, String situation,
                                                                List<String> situationState, Integer hasFeedBack, Pageable pageable) {
        return biddingPackageVendorService.findByBiddingPackage(cid, biddingPackageCode, state, toTime,
                statusEvaluation, situation, situationState, hasFeedBack, pageable);
    }

    public List<PartQuotationFinanceDto> getEvaluationFinalBP(Long cid, String uid, EvaluationDocumentCommand command) {
        return evaluationDocumentService.getEvaluationFinal(cid, uid, command);
    }

    @Transactional
    public List<PartQuotationFinanceDto> getEvaluationFinanceBP(Long cid, String uid, EvaluationDocumentCommand command, String reOffer) {
        return evaluationDocumentService.getEvaluationFinance(cid, uid, command, reOffer);
    }

    @Transactional
    public Object createUserVU(Long cid, String uid, PortalCreateUserCommand cmd) {
        return vendorUserService.createUser(cid, uid, cmd);
    }

    @Transactional
    public BiddingPackageVendor changeStateBPV(Long cid, String uid, String id, BpVendorChangeStateCommand cmd) {
        return biddingPackageVendorService.changeState(cid, uid, id, cmd);
    }

    public Page<CheckListDto> checklistAssigneds(Long cid, String uid, List<String> states, List<String> biddingPackageCode,
                                                 List<String> prNumber, Map<String, Object> params, Pageable pageable) {
        return checkListService.assigned(cid, uid, states, biddingPackageCode, prNumber, params, pageable);
    }

    public HashMap checklistAssignSum(Long cid, String uid, List<String> states) {
        return checkListService.assignedSum(cid, uid, states);
    }
}
