package com.xdp.api;

import com.xdp.command.BoRequestReportCreateUpdateCommand;
import com.xdp.command.BoRequestReportStateCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BiddingPackageLetterService;
import com.xdp.service.BoRequestReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bid-open-request-report")
public class BidOpenRequestReportApi {
    private final BoRequestReportService boRequestReportService;
    private final BiddingPackageLetterService biddingPackageLetterService;

    @GetMapping("/{id}")
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
                                  @RequestHeader("uid") String uid,
                                  @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(boRequestReportService.findOne(companyId, id));
    }

    @PostMapping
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
