package com.xdp.api;

import com.xdp.command.*;
import com.xdp.dto.FilterTenderNoticeDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.tenant.TenantNotFoundException;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.MobileService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.text.ParseException;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mobile")
public class MobileApi {
    private final MobileService mobileService;

    @PostMapping("/single-contract/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterTenderNotice(@RequestHeader("uid") String uid,
                                             @RequestHeader("cid") Long cid,
                                             @RequestBody SingleContractFilterCommand command,
                                             Pageable pageable) {

        try {
            return ResponseUtils.handlerSuccess(mobileService.findAllSingleContract(cid, uid, command, pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping(value = "/tender-notice/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody FilterTenderNoticeDto filter,
                                 @RequestParam(required = false) String letter,
                                 Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(mobileService.filterTenderNotice(cid, uid, filter, letter, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    //API get one
    @GetMapping("/tender-notice/get-by-id/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getOneTenderNotice(@RequestHeader(value = "cid", required = false) Long cid,
                                             @RequestHeader(value = "uid", required = false) String uid,
                                             @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(mobileService.tenderNoticeGetById(cid, uid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/purchase-requisition")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String uid,
                                 @RequestParam(required = false) String query, @RequestParam(required = false) List<String> priority,
                                 @RequestParam(required = false) List<String> requesterUnit, @RequestParam(required = false) List<String> prType,
                                 @RequestParam(required = false) List<String> requester,
                                 @RequestParam(required = false) List<String> state,
                                 @RequestParam(required = false) List<String> buyerCodes,
                                 @RequestParam(required = false) String from, @RequestParam(required = false) String to,
                                 @RequestParam(required = false) List<String> costEstimateProcessing, Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(mobileService.filterPR(companyId, uid, query, priority,
                    requesterUnit, prType, requester, state, from, to, costEstimateProcessing, buyerCodes, pageable));
        } catch (ParseException ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/purchase-requisition/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                  @PathVariable("id") String purchaseRequisitionId) {
        return ResponseUtils.handlerSuccess(mobileService.findOnePR(companyId, userId, purchaseRequisitionId));
    }

    @GetMapping("/bidding-package")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestParam(required = false) String query,
                                 @RequestParam(required = false) List<String> state,
                                 @RequestParam(required = false) List<String> partState,
                                 @RequestParam(required = false) List<String> code,
                                 @RequestParam(required = false) List<String> biddingType,
                                 @RequestParam(required = false) List<String> vendorSelectionMethod,
                                 @RequestParam(required = false) List<String> contractType,
                                 @RequestParam(required = false) List<String> biddingPackageType,
                                 @RequestParam(required = false) List<String> prNumbers,
                                 @RequestParam(required = false) List<String> buyerCodes,
                                 @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Instant closeTimeStart,
                                 @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Instant closeTimeEnd,
                                 @RequestParam(required = false, defaultValue = "1") Integer sortRecord,
                                 @RequestParam(required = false) Integer canceled,
                                 @RequestParam(required = false) Integer canCancel,
                                 @RequestParam(required = false) Boolean canCreateDocumentary,
                                 @RequestParam(required = false) Boolean hasPrOverPriceCeiling,
                                 Pageable pageable) throws TenantNotFoundException {
        return ResponseUtils.handlerSuccess(mobileService.filterBP(companyId, userId, query, state, partState, code, biddingType,
                vendorSelectionMethod, contractType, biddingPackageType, prNumbers, buyerCodes, canceled, canCancel, canCreateDocumentary,hasPrOverPriceCeiling, closeTimeStart, closeTimeEnd, sortRecord, pageable));
    }

    @GetMapping("/bidding-package/{code}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOneBP(@RequestHeader("cid") Long companyId,
                                    @PathVariable("code") String code,
                                    @RequestParam(required = false) String props) {
        return ResponseUtils.handlerSuccess(mobileService.findOneDetailBP(companyId, code, props));
    }

    @GetMapping("/bidding-package/filter-general")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterGeneralBiddingPackage(@RequestHeader("cid") Long companyId,
                                                      BpGeneralCriteria criteria,
                                                      @RequestHeader("uid") String userId,
                                                      Pageable pageable) {
        return ResponseUtils.handlerSuccess(mobileService.filterGeneralBiddingPackageBP(companyId, userId, criteria, pageable));
    }

    @GetMapping("/bidding-package/{code}/items")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterItemsByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                      @PathVariable("code") String code, Pageable pageable) {
        return ResponseUtils.handlerSuccess(mobileService.findByBiddingPackage(companyId, code, pageable));
    }

    @GetMapping(value = "/document/{refType}/{refId}/signed")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getSignedByRefId(@RequestHeader("cid") Long cid,
                                           @RequestHeader("uid") String uid,
                                           @PathVariable("refType") String refType,
                                           @PathVariable("refId") String refId,
                                           @RequestParam(required = false) String contentType,
                                           @RequestParam(required = false) String contentId,
                                           Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(mobileService.filterSignedByRefBP(refType, refId, contentType, contentId, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "/document/{refType}/{refId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByRefId(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @PathVariable("refType") String refType,
                                     @PathVariable("refId") String refId,
                                     @RequestParam(required = false) String createBy,
                                     Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(mobileService.filterByRefBP(cid, uid, refType, refId, createBy, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("bidding-package-vendor/{bpCode}/list")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterVendorByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                       @PathVariable("bpCode") String biddingPackageCode,
                                                       @RequestParam(required = false) List<String> state,
                                                       @RequestParam(required = false) String toTime,
                                                       @RequestParam(required = false) String statusEvaluation,
                                                       @RequestParam(required = false) String situation,
                                                       @RequestParam(required = false) List<String> situationState,
                                                       @RequestParam(required = false) Integer hasFeedBack,
                                                       Pageable pageable) {
        return ResponseUtils.handlerSuccess(
                mobileService.findByBiddingPackageBP(companyId, biddingPackageCode, state, toTime,
                        statusEvaluation, situation, situationState, hasFeedBack, pageable)
        );
    }

    @PostMapping("/evaluation-document/get-evaluation/final")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity getEvaluationFinal(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @RequestParam(required = false) String versionBidding,
                                             @RequestBody() EvaluationDocumentCommand command) {
        return ResponseUtils.handlerSuccess(mobileService.getEvaluationFinalBP(cid, uid, command));
    }

    @PostMapping("/evaluation-document/get-evaluation/finance")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity getEvaluationFinance(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @RequestBody() EvaluationDocumentCommand command,
                                               @RequestParam(required = false, defaultValue = "0") String reOffer) {
        return ResponseUtils.handlerSuccess(mobileService.getEvaluationFinanceBP(cid, uid, command, reOffer));
    }

    @PostMapping(value = "/vendor-user/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createUser(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @RequestBody @Valid PortalCreateUserCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(mobileService.createUserVU(cid, uid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/bidding-package-vendor/change-state/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeState(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @PathVariable("id") String id,
                                      @RequestBody @Valid BpVendorChangeStateCommand cmd) {
        return ResponseUtils.handlerSuccess(mobileService.changeStateBPV(cid, uid, id, cmd));
    }

    @GetMapping("/check-list/assigned")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity checklistAssigneds(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @RequestParam(required = false) List<String> states,
                                             @RequestParam(required = false) List<String> biddingPackageCode,
                                             @RequestParam(required = false) List<String> prNumber,
                                             @RequestParam(required = false) Map<String, Object> params,
                                             Pageable pageable) {
        return ResponseUtils.handlerSuccess(mobileService.checklistAssigneds(
                cid, uid, states, biddingPackageCode, prNumber, params, pageable));
    }

    @GetMapping("/check-list/assigned/sum")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity checklistAssignSum(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @RequestParam(required = false) List<String> states) {
        return ResponseUtils.handlerSuccess(mobileService.checklistAssignSum(cid, uid, states));
    }

}
