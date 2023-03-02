package com.xdp.api;

import com.xdp.command.BidsOpenReportCreateUpdateCommand;
import com.xdp.command.BidsOpenReportStateCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BidsOpenReportService;
import com.xdp.service.BidsVendorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bids-open-report")
public class BidsOpenReportApi {
    private final BidsOpenReportService bidsOpenReportService;
    private final BidsVendorService bidsVendorService;

    @GetMapping("/{id}")
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
                                  @RequestHeader("uid") String uid,
                                  @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(bidsOpenReportService.findOne(companyId, uid, id));
    }

    @GetMapping("/{id}/vendor-info")
    public ResponseEntity findVendorInfos(@RequestHeader("cid") Long companyId,
                                          @RequestHeader("uid") String userId,
                                          @PathVariable("id") String bidsOpenReportId){
        return ResponseUtils.handlerSuccess(bidsVendorService.filterInfoRelatedVendors
                (companyId, userId, bidsOpenReportId));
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
}
