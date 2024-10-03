package com.xdp.api;

import com.xdp.command.BidsOpenReportCreateUpdateCommand;
import com.xdp.command.BidsOpenReportStateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.BidsOpenReportService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bids-open-report")
public class BidsOpenReportApi {
    private final BidsOpenReportService bidsOpenReportService;

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
                                  @RequestHeader("uid") String uid,
                                  @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(bidsOpenReportService.findOne(companyId, uid, id));
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestBody  BidsOpenReportCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(bidsOpenReportService.create(companyId, userId, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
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
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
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
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String userId,
                                                 @PathVariable String biddingPackageCode,
                                                 @RequestParam(required = false) String type){
        return ResponseUtils.handlerSuccess(bidsOpenReportService.filterByBiddingPackage
                (companyId, userId, biddingPackageCode, type));
    }

    @GetMapping("/bidding-package/{biddingPackageCode}/overview-quotation")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOverviewQuotation(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String userId,
                                                 @PathVariable String biddingPackageCode,
                                                @RequestParam(required = false, defaultValue = "0") String reOffer) {
        return ResponseUtils.handlerSuccess(bidsOpenReportService.findQuotationOfVendor(companyId, biddingPackageCode, reOffer));
    }

    @GetMapping("/bidding-package/{biddingPackageCode}/base-info")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findBaseInfo(@RequestHeader("cid") Long companyId,
                                       @RequestHeader("uid") String userId,
                                       @PathVariable String biddingPackageCode,
                                       @RequestParam String type,
                                       @RequestParam(required = false) String state,
                                       @RequestParam(required = false) Boolean hasQuotation){
        return ResponseUtils.handlerSuccess(bidsOpenReportService.findBaseInfo(companyId, biddingPackageCode, type, state, hasQuotation));
    }

    @PostMapping("/sync-approve")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncApprove(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            bidsOpenReportService.syncApprove(cid, uid, request);
            bidsOpenReportService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                bidsOpenReportService.checkLogError(request.toString() , ex.toString());
            } else {
                bidsOpenReportService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-reject")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncReject(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            bidsOpenReportService.syncReject(cid, uid, request);
            bidsOpenReportService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                bidsOpenReportService.checkLogError(request.toString() , ex.toString());
            } else {
                bidsOpenReportService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);

        }
    }

    @PostMapping("/sync-waiting")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncWaiting(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            bidsOpenReportService.syncWaiting(cid, uid, request);
            bidsOpenReportService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                bidsOpenReportService.checkLogError(request.toString() , ex.toString());
            } else {
                bidsOpenReportService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-cancel")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncCancel(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            bidsOpenReportService.syncCancel(cid, uid, request);
            bidsOpenReportService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            bidsOpenReportService.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }
}
