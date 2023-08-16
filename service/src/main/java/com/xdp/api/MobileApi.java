package com.xdp.api;

import com.xdp.command.RegistryBiddingPackageCommand;
import com.xdp.command.SingleContractFilterCommand;
import com.xdp.command.SubmitBiddingPackageDocumentCommand;
import com.xdp.dto.FilterTenderNoticeDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.MobileService;
import com.xdp.service.PortalService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.text.ParseException;
import java.util.List;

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
                                 @RequestParam(required = false) List<String> requester, @RequestParam(required = false) List<String> state,
                                 @RequestParam(required = false) String from, @RequestParam(required = false) String to,
                                 @RequestParam(required = false) List<String> costEstimateProcessing, Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(mobileService.filterPR(companyId, uid, query, priority,
                    requesterUnit, prType, requester, state, from, to, costEstimateProcessing, pageable));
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
}
