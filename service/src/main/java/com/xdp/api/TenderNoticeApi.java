package com.xdp.api;

import com.xdp.command.TenderNoticeCreateCommand;
import com.xdp.command.TenderNoticeUpdateCommand;
import com.xdp.dto.FilterTenderNoticeDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.TenderNotice;
import com.xdp.service.TenderNoticeService;
import com.xdp.utils.constant.EBidPermission;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/tender-notice")
public class TenderNoticeApi extends BaseApi<TenderNotice, String> {

    private final TenderNoticeService tenderNoticeService;

    public TenderNoticeApi(TenderNoticeService service) {
        super(service);
        this.tenderNoticeService = service;
    }

    //API filter get list
    @PostMapping("/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterTenderNotice(@RequestHeader("cid") Long cid,
                                             @RequestHeader(value = "uid", required = false) String uid,
                                             @RequestBody FilterTenderNoticeDto filter,
                                             @RequestParam(required = false) String letter,
                                             Pageable pageable) {

        try {
            return ResponseUtils.handlerSuccess(tenderNoticeService.filterTenderNotice(cid, uid, filter, letter, pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/filter/portal")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity filterTenderNoticePortal(@RequestHeader(value = "cid", required = false) Long cid,
                                                   @RequestHeader(value = "uid", required = false) String uid,
                                                   @RequestBody FilterTenderNoticeDto filter,
                                                   @RequestParam(required = false) String letter,
                                                   Pageable pageable) {

        try {
            return ResponseUtils.handlerSuccess(tenderNoticeService.filterTenderNoticePortal(cid, uid, filter, letter, pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API get one
    @GetMapping("/get-by-id/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getOneTenderNotice(@RequestHeader(value = "cid", required = false) Long cid,
                                             @RequestHeader(value = "uid", required = false) String uid,
                                             @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(tenderNoticeService.getById(cid, uid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/get-by-id/{id}/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getTenderNoticePortal(@RequestHeader(value = "cid", required = false) Long cid,
                                                @RequestHeader(value = "uid", required = false) String uid,
                                                @PathVariable("id") String id,
                                                @PathVariable("biddingCode") String biddingCode) {

        try {
            return ResponseUtils.handlerSuccess(tenderNoticeService.getByIdV2(cid, uid, id, biddingCode));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/get-by-code/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByBiddingCode(@RequestHeader(value = "cid", required = false) Long cid,
                                           @RequestHeader(value = "uid", required = false) String uid,
                                           @RequestParam() String type,
                                           @PathVariable("biddingCode") String biddingCode) {

        try {
            return ResponseUtils.handlerSuccess(tenderNoticeService.getByBiddingCode(cid, uid, type, biddingCode));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API create
    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createTenderNotice(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @RequestBody @Valid TenderNoticeCreateCommand command) {

        try {
            return ResponseUtils.handlerSuccess(tenderNoticeService.create(cid, uid, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API update
    @PutMapping("/update/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateTenderNotice(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @PathVariable("id") String id,
                                             @RequestBody @Valid TenderNoticeUpdateCommand command) {

        try {
            return ResponseUtils.handlerSuccess(tenderNoticeService.update(cid, uid, id, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //up post
    @PutMapping("/up-post/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity upPostTenderNotice(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(tenderNoticeService.upPost(cid, uid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //get field database
    @GetMapping("/get-field/{application}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getFieldTenderNotice(@RequestHeader(value = "cid", required = false) Long cid,
                                               @RequestHeader(value = "uid", required = false) String uid,
                                               @PathVariable("application") String application) {

        try {
            return ResponseUtils.handlerSuccess(tenderNoticeService.fieldInDatabase(application));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API change state
    @PutMapping("/delete/{id}")
    @ActionMapping(action = {EBidPermission.DELETE, EBidPermission.ADMIN})
    public ResponseEntity deleteTenderNotice(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(tenderNoticeService.deleteById(cid, uid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/preview/{id}")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity fillFormTenderNotice(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(tenderNoticeService.fillForm(cid, uid, id, false));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/test/{id}")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateNewOpenClosed(@RequestHeader("cid") Long cid,
                                              @RequestHeader("uid") String uid,
                                              @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(tenderNoticeService.updateNewOpenClosed(cid, uid, id, "", Instant.now(), Instant.now()));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
