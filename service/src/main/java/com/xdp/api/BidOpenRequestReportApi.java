package com.xdp.api;

import com.xdp.command.BoRequestReportCreateUpdateCommand;
import com.xdp.command.BoRequestReportStateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BiddingPackageLetterService;
import com.xdp.service.BoRequestReportService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bid-open-request-report")
public class BidOpenRequestReportApi {
    private final BoRequestReportService boRequestReportService;
    private final BiddingPackageLetterService biddingPackageLetterService;

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
                                  @RequestHeader("uid") String uid,
                                  @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(boRequestReportService.findOne(companyId, id));
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody @Valid BoRequestReportCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(boRequestReportService.create(companyId, uid, command));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String uid,
                                 @PathVariable("id") String id,
                                 @RequestBody @Valid BoRequestReportCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(boRequestReportService.update(companyId, uid, id, command));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PutMapping("/{id}/change-state")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeState(@RequestHeader("cid") Long companyId,
                                      @RequestHeader("uid") String uid,
                                      @PathVariable("id") String id,
                                      @RequestBody BoRequestReportStateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(boRequestReportService.changeState(companyId, uid, id, command.getNextState()));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }
}
