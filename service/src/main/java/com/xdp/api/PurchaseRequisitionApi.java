package com.xdp.api;

import com.xdp.command.CostEstimateSigningCommand;
import com.xdp.command.PurchaseRequisitionCreateCommand;
import com.xdp.dto.PurchaseRequisitionDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.PurchaseRequisitionItemService;
import com.xdp.service.PurchaseRequisitionService;

import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



import java.text.ParseException;
import java.util.List;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/purchase-requisition")
public class PurchaseRequisitionApi {
    private final PurchaseRequisitionService purchaseRequisitionService;
    private final PurchaseRequisitionItemService purchaseRequisitionItemService;

    @GetMapping()
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String uid,
                                 @RequestParam(required = false) String query, @RequestParam(required = false) List<String> priority,
                                 @RequestParam(required = false) List<String> requesterUnit, @RequestParam(required = false) List<String> prType,
                                 @RequestParam(required = false) List<String> requester, @RequestParam(required = false) List<String> state,
                                 @RequestParam(required = false) List<String> buyerCodes,
                                 @RequestParam(required = false) String from, @RequestParam(required = false) String to,
                                 @RequestParam(required = false) List<String> costEstimateProcessing, Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(purchaseRequisitionService.filter(companyId, uid, query, priority,
                    requesterUnit, prType, requester, state, from, to, costEstimateProcessing, buyerCodes, pageable));
        } catch (ParseException ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/enquire-quotation")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterByRfq(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String uid,
                                      @RequestParam(required = false) String query, @RequestParam(required = false) List<String> priority,
                                      @RequestParam(required = false) List<String> requesterUnit, @RequestParam(required = false) List<String> prType,
                                      @RequestParam(required = false) List<String> estimator, @RequestParam(required = false) List<String> processState,
                                      @RequestParam(required = false) String estimateReceivingFrom,
                                      @RequestParam(required = false) String estimateReceivingTo,
                                      @RequestParam(required = false) String purchaseRequisitionUserCreateId,
                                      Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(purchaseRequisitionService.filterPREnquireRFQ
                    (companyId, uid, query, priority, requesterUnit, prType, estimator, processState, estimateReceivingFrom, estimateReceivingTo, purchaseRequisitionUserCreateId, pageable));
        } catch (ParseException ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/{id}/items")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findItemsByPR(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String uid,
                                        @PathVariable("id") String purchaseRequisitionId,
                                        Pageable pageable) {
        return ResponseUtils.handlerSuccess(purchaseRequisitionItemService.findByIdOfPurchaseRequisition
                (companyId, purchaseRequisitionId, pageable));
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                  @PathVariable("id") String purchaseRequisitionId) {
        return ResponseUtils.handlerSuccess(purchaseRequisitionService.findOne(companyId, userId, purchaseRequisitionId));
    }

//    @PostMapping()
//    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
//    public ResponseEntity create(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
//                                 @RequestBody @Valid PurchaseRequisitionDto payload) {
//        try {
//            return ResponseUtils.handlerSuccess(purchaseRequisitionService.create(payload, userId, companyId));
//        } catch (Exception exception) {
//            return ResponseUtils.handlerException(exception);
//        }
//    }

    @PutMapping("")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity update(
            @RequestBody PurchaseRequisitionDto payload,
            @RequestHeader("uid") String userId,
            @RequestHeader("cid") Long companyId) {

        return ResponseUtils.handlerSuccess(purchaseRequisitionService.update(payload, userId, companyId));
    }

    @PostMapping()
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @RequestBody PurchaseRequisitionCreateCommand createCommand) {
        try {
            return ResponseUtils.handlerSuccess(purchaseRequisitionService.create(companyId, userId, createCommand));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @GetMapping("/available-items")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterAvailablePrItemsByPrs(@RequestHeader("cid") Long companyId,
                                                      @RequestHeader("uid") String userId,
                                                      @RequestParam("prIds") Set<String> prIds,
                                                      @RequestParam(name = "notInIds", required = false) Set<String> ignoreIds,
                                                      String query,
                                                      Pageable pageable) {
        return ResponseUtils.handlerSuccess(
                purchaseRequisitionItemService.filterAvailablePrItems(companyId, prIds, ignoreIds, query, pageable)
        );
    }

    @GetMapping("/available/{prType:.+}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findAvailablePrByType(@RequestHeader("cid") Long companyId,
                                                @RequestHeader("uid") String userId,
                                                @PathVariable("prType") String prType,
                                                @RequestParam(name = "biddingPackageCode", required = false) String biddingPackageCode) {
        if ("All".equalsIgnoreCase(prType)) {
            // Nếu prType là "All", thiết lập giá trị để lấy tất cả
            prType = ""; // Hoặc có thể để là null tùy theo logic trong service
        }
        return ResponseUtils.handlerSuccess(
                purchaseRequisitionService.findAvailablePrByType(companyId, userId, prType, 0, true, biddingPackageCode)
        );
    }

    @GetMapping("/available-all/{prType}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findAvailablePrAllByType(@RequestHeader("cid") Long companyId,
                                                   @RequestHeader("uid") String userId,
                                                   @PathVariable("prType") String prType) {
        return ResponseUtils.handlerSuccess(purchaseRequisitionService.findAvailablePrByType(companyId, userId, prType, 0));
    }

    @GetMapping("/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterByPrNumbers(@RequestHeader("cid") Long companyId,
                                            @RequestHeader("uid") String userId,
                                            @RequestParam(value = "prNumbers", required = false) Set<String> prNumbers) {
        return ResponseUtils.handlerSuccess(purchaseRequisitionService.filterByPrNumbers(companyId, userId, prNumbers));
    }

    //    demo test
    @PutMapping("/test")
    public ResponseEntity updateProcessByCET(@RequestHeader("cid") Long companyId,
                                             @RequestHeader("uid") String userId,
                                             @RequestParam String requestUnit) {
        purchaseRequisitionService.test(companyId, userId, requestUnit);
        return ResponseUtils.handlerSuccess();
    }

    //    demo test 1
    @PutMapping("/{prNumber}/process/{eaState}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateProcessByEA(@RequestHeader("cid") Long companyId,
                                            @RequestHeader("uid") String userId,
                                            @PathVariable("eaState") String eaState,
                                            @PathVariable String prNumber) {
        return ResponseUtils.handlerSuccess(purchaseRequisitionService.updateProcessByEstimateAppraisal
                (companyId, eaState, prNumber));
    }

    //    demo test v2
    @PutMapping("/{prNumber}/cost-estimate-process-v2/{cetState}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateProcessByCET(@RequestHeader("cid") Long companyId,
                                             @RequestHeader("uid") String userId,
                                             @PathVariable("cetState") String costEstimateTeamState,
                                             @PathVariable Set<String> prNumber) {
        purchaseRequisitionService.updateCostEstimateProcessV2(companyId, costEstimateTeamState, prNumber);
        return ResponseUtils.handlerSuccess();
    }

    @GetMapping("/bidding-package/{code}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String userId,
                                                 @PathVariable("code") String biddingPackageCode) {
        return ResponseUtils.handlerSuccess(purchaseRequisitionService.findPrRelateBiddingPackage(companyId, userId, biddingPackageCode));
    }

    @PostMapping("/update-buyer")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity updateBuyerForPR(@RequestHeader("cid") Long companyId,
                                           @RequestHeader("uid") String userId,
                                           @RequestBody Object cmd) {
        return ResponseUtils.handlerSuccess(purchaseRequisitionService.updateBuyerForPR(companyId, cmd));
    }

    @PostMapping("/update-all-buyer")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity updateAllBuyerForPR(@RequestHeader("cid") Long companyId,
                                              @RequestHeader("uid") String userId) {
        return ResponseUtils.handlerSuccess(purchaseRequisitionService.updateAllBuyerForPR(companyId));
    }

    @PostMapping("/grant-user-org/{prNumber}")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity grantUserAndOrg(@RequestHeader("cid") Long companyId,
                                          @RequestHeader("uid") String userId,
                                          @PathVariable String prNumber) {
        return ResponseUtils.handlerSuccess(purchaseRequisitionService.grantUserAndOrg(companyId, null, prNumber));
    }

    @PostMapping("/update-bidding-package")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity updateBiddingPackageCodeToPr(@RequestHeader("cid") Long companyId,
                                                       @RequestHeader("uid") String userId,
                                                       @RequestBody List<String> prNumbers) {
        return ResponseUtils.handlerSuccess(purchaseRequisitionService.updateBiddingPackageCodeToPr(companyId, prNumbers));
    }

    @PostMapping("/update-cost/{id}")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity updateCostEstimateRefNo(@RequestHeader("cid") Long companyId,
                                                  @RequestHeader("uid") String userId,
                                                  @PathVariable String id,
                                                  @RequestBody CostEstimateSigningCommand command) {
        return ResponseUtils.handlerSuccess(purchaseRequisitionService.updateCostEstimateRefNo(companyId, userId, id, command));
    }

    @GetMapping("/rfq")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterForRfq(@RequestHeader("cid") Long companyId,
                                       @RequestHeader("uid") String uid,
                                       @RequestParam(required = false) String fromDate,
                                       @RequestParam(required = false) String toDate,
                                       @RequestParam(required = false) List<String> purchaseRequisitionUserCreateId,
                                       @RequestParam(required = false) List<String> processState,
                                       @RequestParam(required = false) String query,
                                       Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(purchaseRequisitionService.filterForRfq(companyId, uid, query, fromDate, toDate, purchaseRequisitionUserCreateId, processState, pageable));
        } catch (ParseException ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}

