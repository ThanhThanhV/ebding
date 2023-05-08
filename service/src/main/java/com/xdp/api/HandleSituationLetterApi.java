package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.command.HsCreateUpdateCommand;
import com.xdp.command.HsStateCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.HandleSituationLetterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/handle-situation-letter")
public class HandleSituationLetterApi {
    private final HandleSituationLetterService handleSituationLetterService;

    @PostMapping
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @RequestBody @Valid HsCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.create(companyId, actorId, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @PathVariable String id) {
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.findOne(companyId, actorId, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @PathVariable String id,
                                 @RequestBody @Valid HsCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.update(companyId, actorId, id, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/by-bidding-package/{code}")
    public ResponseEntity getByBiddingPackageCode(@RequestHeader("cid") Long companyId,
                                                  @RequestHeader("uid") String actorId,
                                                  @PathVariable String code,
                                                  @RequestParam(required = false, defaultValue = "PROPOSE") String cateGory,
                                                  @RequestParam(required = false, defaultValue = "RE_OFFER") String method) {
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.getByBiddingPackageCode(
                    companyId, actorId, code, cateGory, method));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping("/{id}/change-state")
    public ResponseEntity changState(@RequestHeader("cid") Long companyId,
                                     @RequestHeader("uid") String actorId,
                                     @PathVariable String id,
                                     @RequestBody HsStateCommand command){
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.changeState(companyId, actorId, id, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/bidding-package/{code}/filter")
    public ResponseEntity filterByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String actorId,
                                                 @PathVariable String code,
                                                 @RequestParam(required = false) String state,
                                                 @RequestParam(required = false, defaultValue = "PROPOSE") String categoryCode,
                                                 @RequestParam(required = false, defaultValue = "RE_OFFER") String method,
                                                 @RequestParam(required = false) Boolean negotiateInvitation){
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.filterByBiddingPackageV2
                    (companyId, code,  method, categoryCode, negotiateInvitation, state));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/bidding-package/{code}/vendors")
    public ResponseEntity filterVendorsByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String actorId,
                                                 @PathVariable String code,
                                                 @RequestParam(required = false) String state,
                                                 @RequestParam(required = false, defaultValue = "PROPOSE") String categoryCode,
                                                 @RequestParam(required = false, defaultValue = "RE_OFFER") String method,
                                                 @RequestParam(required = false) Boolean negotiateInvitation,
                                                 @RequestParam(required = false) String order,
                                                 @RequestParam(required = false) String groupVersion){
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.filterVendorsByBiddingPackage
                    (companyId, code,  method, categoryCode, negotiateInvitation, state, order, groupVersion));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/bidding-package/{code}/submit-vendors")
    public ResponseEntity filterSubmitVendors(@RequestHeader("cid") Long companyId,
                                                @RequestHeader("uid") String actorId,
                                                @PathVariable String code){
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.filterSubmitVendors(companyId, actorId, code));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/bidding-package/{code}/re-offer-vendors")
    public ResponseEntity filterReOfferVendorHistory(@RequestHeader("cid") Long companyId,
                                              @RequestHeader("uid") String actorId,
                                              @PathVariable String code,
                                              @RequestParam(required = false) String groupVersion){
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.filterSubmitVendorHistory
                    (companyId, actorId, code, groupVersion));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
