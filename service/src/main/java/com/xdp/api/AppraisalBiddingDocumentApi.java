package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.command.AppraisalBiddingDocumentCreateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.AppraisalBiddingDocument;
import com.xdp.service.AppraisalBiddingDocumentService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/appraisal-bidding-document")
public class AppraisalBiddingDocumentApi extends BaseApi<AppraisalBiddingDocument, String> {

    private final AppraisalBiddingDocumentService appraisalBiddingDocumentService;

    public AppraisalBiddingDocumentApi(AppraisalBiddingDocumentService service) {
        super(service);
        this.appraisalBiddingDocumentService = service;
    }

    //API filter get list
    @GetMapping("/get-all/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAllAppraisalBiddingDocument(@RequestHeader("cid") Long cid,
                                                         @RequestHeader("uid") String uid,
                                                         @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(appraisalBiddingDocumentService.getAllAppraisalBiddingDocument(id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API get one
    @GetMapping("/get-by-id/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getOneAppraisalBiddingDocument(@RequestHeader("cid") Long cid,
                                                         @RequestHeader("uid") String uid,
                                                         @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(appraisalBiddingDocumentService.getOneAppraisalBiddingDocument(id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API create
    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createAppraisalBiddingDocument(@RequestHeader("cid") Long cid,
                                                         @RequestHeader("uid") String uid,
                                                         @RequestBody @Valid AppraisalBiddingDocumentCreateCommand command) {

        try {
            return ResponseUtils.handlerSuccess(appraisalBiddingDocumentService.createAppraisalBiddingDocument(cid, uid, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API update
//    @PutMapping("/update/{id}")
//    public ResponseEntity updateAppraisalBiddingDocument(@RequestHeader("cid") Long cid,
//                                                @RequestHeader("uid") String uid,
//                                                @PathVariable("id") String id,
//                                                @RequestBody @Valid AppraisalBiddingDocumentCreateCommand command) {
//
//        try {
//            return ResponseUtils.handlerSuccess(appraisalBiddingDocumentService.updateAppraisalBiddingDocument(cid, uid, id, command));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }

    //API change state
    @PutMapping("/change-state/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeStateBiddingDocument(@RequestHeader("cid") Long cid,
                                                     @RequestHeader("uid") String uid,
                                                     @PathVariable(value = "id") String id,
                                                     @RequestParam() String state) {
        try {
            return ResponseUtils.handlerSuccess(appraisalBiddingDocumentService.changeState(cid, uid, id, state));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
