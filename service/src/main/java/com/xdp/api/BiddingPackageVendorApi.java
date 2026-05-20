package com.xdp.api;

import com.xdp.command.BiddingPackageVendorCreateCommand;
import com.xdp.command.BiddingPackageVendorUpdateCommand;
import com.xdp.command.BpVendorChangePushLetterStateCommand;
import com.xdp.command.BpVendorChangeStateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.service.BiddingPackageVendorService;
import com.xdp.utils.ValidList;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.text.ParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/bidding-package-vendor")
public class BiddingPackageVendorApi extends BaseApi<BiddingPackageVendor, String> {

    private final BiddingPackageVendorService biddingPackageVendorService;

    public BiddingPackageVendorApi(BiddingPackageVendorService service) {
        super(service);
        this.biddingPackageVendorService = service;
    }

    @PostMapping(value = "/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create2(@RequestHeader("uid") String userId,
                                  @RequestHeader("cid") Long companyId,
                                  @RequestBody @Valid BiddingPackageVendorCreateCommand payload) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageVendorService.create2(payload, userId, companyId), this.defaultDto);
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @PutMapping(value = "/update/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update2(@RequestHeader("uid") String userId,
                                  @RequestHeader("cid") Long companyId,
                                  @PathVariable("id") String id,
                                  @RequestBody @Valid BiddingPackageVendorUpdateCommand payload) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageVendorService.update2(companyId, userId, id, payload), this.defaultDto);
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @PutMapping(value = "/update-selection-reason")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateSelectionReason(@RequestHeader("uid") String userId,
                                  @RequestHeader("cid") Long companyId,
                                  @RequestBody List<Map<String,String>> payload) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageVendorService.updateSelectionReason(companyId, userId, payload), this.defaultDto);
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @PostMapping(value = "/update_or_create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("uid") String userId,
                                 @RequestHeader("cid") Long companyId,
                                 @RequestBody @Valid ValidList<BiddingPackageVendorCreateCommand> payloads) {
        try {
            return ResponseUtils.handlerSuccess(
                    biddingPackageVendorService.bulkUpdateOrCreate(payloads.getList(), userId, companyId), this.defaultDto);
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @GetMapping("/{bpCode}/list")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterVendorByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                       @PathVariable("bpCode") String biddingPackageCode,
                                                       @RequestParam(required = false) List<String> state,
                                                       @RequestParam(required = false) String toTime,
                                                       @RequestParam(required = false) String statusEvaluation,
                                                       @RequestParam(required = false) String situation,
                                                       @RequestParam(required = false) List<String> situationState,
                                                       @RequestParam(required = false) Integer hasFeedBack,
                                                       Pageable pageable) {
        return ResponseUtils.handlerSuccess(
                biddingPackageVendorService.findByBiddingPackage(companyId, biddingPackageCode, state, toTime,
                        statusEvaluation, situation, situationState, hasFeedBack, pageable)
        );
    }

    @PostMapping("/change-state/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeState(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @PathVariable("id") String id,
                                      @RequestBody @Valid BpVendorChangeStateCommand cmd) {
        return ResponseUtils.handlerSuccess(biddingPackageVendorService.changeState(cid, uid, id, cmd));
    }

    @PostMapping("/change-push-state/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changePushLetterState(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable("id") String id,
                                                @RequestBody @Valid BpVendorChangePushLetterStateCommand cmd) {
        return ResponseUtils.handlerSuccess(biddingPackageVendorService.changePushLetterState(cid, uid, id, cmd));
    }

    @GetMapping("/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterByIds(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @RequestParam(required = false) Set<String> ids) {
        return ResponseUtils.handlerSuccess(biddingPackageVendorService.filterByIds(cid, uid, ids));
    }

    @GetMapping("/test")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity test(@RequestHeader("cid") Long cid,
                               @RequestHeader("uid") String uid,
                               @RequestParam(required = false) String id) {
        return ResponseUtils.handlerSuccess(biddingPackageVendorService.test(cid, id));
    }


    @GetMapping("/bidding-package/{biddingPackageCode}/milestone")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findMileStone(@RequestHeader("cid") Long companyId,
                                        @RequestHeader("uid") String uid,
                                        @PathVariable("biddingPackageCode") String biddingPackageCode) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageVendorService.findVendorsByMilestone(companyId, uid, biddingPackageCode));
        } catch (ParseException parseException) {
            return ResponseUtils.handlerException(parseException);
        }
    }

    @PostMapping(value = "/verify-from-sap")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity verifyFromSAP(@RequestHeader("uid") String userId,
                                        @RequestHeader("cid") Long companyId,
                                        @RequestBody Object payload) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageVendorService.verifyFromSAP(companyId, userId, payload));
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @PostMapping(value = "/verify-from-md")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity verifyFromMD(@RequestHeader("uid") String userId,
                                        @RequestHeader("cid") Long companyId,
                                        @RequestBody Object payload) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageVendorService.verifyFromMD(companyId, userId, payload));
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @PostMapping("/change-situation-state/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeSituationState(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @PathVariable("id") String id,
                                               @RequestBody HashMap<String, Object> cmd) {
        return ResponseUtils.handlerSuccess(biddingPackageVendorService.changeSituationState(cid, uid, id, cmd));
    }

    @PostMapping("/verify-vendor/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity verifyVendor(@RequestHeader("cid") Long cid,
                                       @RequestHeader("uid") String uid,
                                       @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(biddingPackageVendorService.verifyVendor(cid, uid, id));
    }
}
