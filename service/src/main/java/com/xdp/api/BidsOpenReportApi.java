package com.xdp.api;

import com.xdp.command.BidsOpenReportCreateUpdateCommand;
import com.xdp.command.BidsOpenReportStateCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BidsOpenReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bids-open-report")
public class BidsOpenReportApi {
    private final BidsOpenReportService bidsOpenReportService;

    @GetMapping("/{id}")
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
                                  @RequestHeader("uid") String uid,
                                  @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(bidsOpenReportService.findOne(companyId, uid, id));
    }

    @PostMapping
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestBody @Valid BidsOpenReportCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(bidsOpenReportService.create(companyId, userId, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable String id,
                                 @RequestBody @Valid BidsOpenReportCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(bidsOpenReportService.update(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PutMapping("/{id}/change-state")
    public ResponseEntity changeState(@RequestHeader("cid") Long companyId,
                                      @RequestHeader("uid") String userId,
                                      @PathVariable String id,
                                      @RequestBody BidsOpenReportStateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(bidsOpenReportService.changeState(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/bidding-package/{biddingPackageCode}")
    public ResponseEntity filterByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String userId,
                                                 @PathVariable String biddingPackageCode,
                                                 @RequestParam(required = false) String type){
        return ResponseUtils.handlerSuccess(bidsOpenReportService.filterByBiddingPackage
                (companyId, userId, biddingPackageCode, type));
    }
}
