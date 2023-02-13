package com.xdp.api;

import com.xdp.bsr.response.BsrResponse;
import com.xdp.command.BiddingDocumentCreateCommand;
import com.xdp.command.BiddingDocumentUpdateCommand;
import com.xdp.dto.FilterBiddingDocumentDto;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.model.TenderNotice;
import com.xdp.service.BiddingDocumentService;
import com.xdp.service.TenderNoticeService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/tender-notice")
public class TenderNoticeApi extends BaseApi<TenderNotice, String> {

    private final TenderNoticeService tenderNoticeService;

    public TenderNoticeApi(TenderNoticeService service) {
        super(service);
        this.tenderNoticeService = service;
    }

    //API filter get list
//    @PostMapping("/filter")
//    public ResponseEntity filterBiddingDocument(@RequestHeader("cid") Long cid,
//                                                @RequestHeader("uid") String uid,
//                                                @RequestBody FilterBiddingDocumentDto filter,
//                                                @RequestParam String letter,
//                                                Pageable pageable) {
//
//        try {
//            return ResponseUtils.handlerSuccess(biddingDocumentService.filterBiddingDocument(cid, uid, filter, letter, pageable));
//        } catch (Exception ex) {
//            return BsrResponse.handlerException(ex);
//        }
//    }
//
//    //API get one
//    @PostMapping("/get-by-id/{id}")
//    public ResponseEntity getOneBiddingDocument(@RequestHeader("cid") Long cid,
//                                                @RequestHeader("uid") String uid,
//                                                @PathVariable("id") String id) {
//
//        try {
//            return ResponseUtils.handlerSuccess(biddingDocumentService.getOneBiddingDocument(cid, uid, id));
//        } catch (Exception ex) {
//            return BsrResponse.handlerException(ex);
//        }
//    }
//
//    //API create
//    @PostMapping("/create")
//    public ResponseEntity createBiddingDocument(@RequestHeader("cid") Long cid,
//                                                @RequestHeader("uid") String uid,
//                                                @RequestBody @Valid BiddingDocumentCreateCommand command) {
//
//        try {
//            return ResponseUtils.handlerSuccess(biddingDocumentService.createBiddingDocument(cid, uid, command));
//        } catch (Exception ex) {
//            return BsrResponse.handlerException(ex);
//        }
//    }
//
//    //API update
//    @PostMapping("/update/{id}")
//    public ResponseEntity updateBiddingDocument(@RequestHeader("cid") Long cid,
//                                                @RequestHeader("uid") String uid,
//                                                @PathVariable("id") String id,
//                                                @RequestBody @Valid BiddingDocumentUpdateCommand command) {
//
//        try {
//            return ResponseUtils.handlerSuccess(biddingDocumentService.updateBiddingDocument(cid, uid, id, command));
//        } catch (Exception ex) {
//            return BsrResponse.handlerException(ex);
//        }
//    }
//    //API change state
//    @PutMapping("/change-state/{id}")
//    public ResponseEntity changeStateBiddingDocument(@RequestHeader("cid") Long cid,
//                                                     @RequestHeader("uid") String uid,
//                                                     @PathVariable(value = "id") String id,
//                                                     @RequestParam() String state) {
//        try {
//            return ResponseUtils.handlerSuccess(biddingDocumentService.changeStateBiddingDocument(cid, uid, id, state));
//        } catch (Exception ex) {
//            return BsrResponse.handlerException(ex);
//        }
//    }
}
