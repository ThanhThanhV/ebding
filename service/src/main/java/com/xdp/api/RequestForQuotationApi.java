package com.xdp.api;

import com.xdp.command.RequestOfQuotationCreateCommand;
import com.xdp.command.RfqIntegrateCommand;
import com.xdp.command.RfqUpdateCommand;
import com.xdp.command.VendorRfqUpdateCommand;
import com.xdp.dto.RequestForQuotationSearchDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.RequestForQuotationItemService;
import com.xdp.service.RequestForQuotationService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.text.ParseException;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/request-for-quotation")
public class RequestForQuotationApi {
    private final RequestForQuotationService requestForQuotationService;
    private final RequestForQuotationItemService requestForQuotationItemService;

//    @GetMapping("/purchase-requisition/{prNumber}")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity filterByPR(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String uid,
//                                     @PathVariable("prNumber") String prNumber, @RequestParam(required = false) List<String> state,
//                                     @RequestParam(required = false) String query, Pageable pageable){
//        return ResponseUtils.handlerSuccess(requestForQuotationService.filterByPR(companyId, uid, query, prNumber, state, pageable));
//    }

    @GetMapping("/{rfqNumber}/items")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterByRfq(@RequestHeader("cid") Long companyId,
                                      @PathVariable("rfqNumber") String rfqNumber,
                                      @Param("")
                                      Pageable pageable){
        return ResponseUtils.handlerSuccess(requestForQuotationItemService.filterByRFQ(companyId, rfqNumber, pageable));
    }

    @GetMapping("/{rfqNumber}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId, @PathVariable("rfqNumber") String rfqNumber){
        return ResponseUtils.handlerSuccess(requestForQuotationService.findOne(companyId, rfqNumber));
    }

    @PostMapping ("/vendor")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterByVendor(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String uid,
                                       @RequestBody RequestForQuotationSearchDto requestForQuotationSearchDto,
                                       Pageable pageable){
        return ResponseUtils.handlerSuccess(requestForQuotationService.filterByVendor(companyId,uid, requestForQuotationSearchDto, pageable));
    }

    @PutMapping("/{rfqNumber}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String actor,
                                 @PathVariable("rfqNumber") String rfqNumber,
                                 @RequestBody RfqUpdateCommand updateCommand) {
        return ResponseUtils.handlerSuccess(requestForQuotationService.update(companyId, actor, rfqNumber, updateCommand));
    }

    @PostMapping()
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String actor,
                                 @RequestBody @Valid RequestOfQuotationCreateCommand createCommand){
        return ResponseUtils.handlerSuccess(requestForQuotationService.create(companyId, actor, createCommand));
    }

//    @PostMapping()
//    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
//    public ResponseEntity create(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
//                                 @RequestBody @Valid RequestForQuotationDto payload) {
//        try {
//            return ResponseUtils.handlerSuccess(requestForQuotationService.create(payload, userId, companyId));
//        } catch (Exception exception) {
//            return ResponseUtils.handlerException(exception);
//        }
//    }

    @PutMapping("send/{rfqNumber}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity pushRFQ(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String actor,
                                 @PathVariable("rfqNumber") String rfqNumber) {
        return ResponseUtils.handlerSuccess(requestForQuotationService.pushRFQ(companyId, actor, rfqNumber));
    }

    @PutMapping("/{rfqNumber}/quotation")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateQuotation(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String actor,
                                          @PathVariable("rfqNumber") String rfqNumber,
                                          @RequestBody @Valid VendorRfqUpdateCommand vendorRfqUpdateCommand){
        return ResponseUtils.handlerSuccess(requestForQuotationService.updateQuotationByVendor(companyId, actor, rfqNumber, vendorRfqUpdateCommand));
    }

    @PostMapping("/integrate")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity integrateQuotation(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String actor,
                                        @RequestBody RfqIntegrateCommand command){
        requestForQuotationService.integrateQuotation(companyId, actor, command);
        return ResponseUtils.handlerSuccess();
    }
    @PutMapping("/{rfqNumber}/evaluate")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateEvaluationResult(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String actor,
                                                 @PathVariable("rfqNumber") String rfqNumber, @RequestBody HashMap<String, String> eval) {
        return ResponseUtils.handlerSuccess(requestForQuotationService.updateEvaluationResult(companyId, actor, rfqNumber, eval));
    }

    @GetMapping("/purchase-requisition/{biddingPackageId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterBypurchaseRequisitionId(@RequestHeader("cid") Long companyId,
                                                        @RequestHeader("uid") String uid,
                                                        @PathVariable("biddingPackageId") String biddingPackageId,
                                                        @RequestParam(required = false) String from,
                                                        @RequestParam(required = false) String to,
                                                        @RequestParam(required = false) List<String> vendor,
                                                        @RequestParam(required = false) List<String> state,
                                                        @RequestParam(required = false) String query, Pageable pageable){
        try {
            return ResponseUtils.handlerSuccess(requestForQuotationService.filterByBiddingPackageId(companyId, uid, query, from, to, vendor, biddingPackageId, state, pageable));
        } catch (ParseException ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/list-rfq-for-cost-estimating")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getListRfqForCostEstimating(@RequestHeader("cid") Long companyId,
                                                        @RequestHeader("uid") String uid,
                                                        @RequestBody HashMap<String, Object> payload){
        try {
            return ResponseUtils.handlerSuccess(requestForQuotationService.getListRfqForCostEstimating(companyId, payload));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PutMapping("receive/{rfqNumber}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity receiveRFQ(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String actor,
                                  @PathVariable("rfqNumber") String rfqNumber) {
        return ResponseUtils.handlerSuccess(requestForQuotationService.receiveRFQ(companyId, actor, rfqNumber));
    }


}
