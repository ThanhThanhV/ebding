package com.xdp.api;

import com.xdp.command.BpApprovalCreateUpdateCommand;
import com.xdp.command.HsStateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BiddingPackageApprovalService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bidding-package-approval")
public class BiddingPackageApprovalApi {
    private final BiddingPackageApprovalService biddingPackageApprovalService;

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @PathVariable String id){
        try {
            return ResponseUtils.handlerSuccess(biddingPackageApprovalService.findOne(companyId, actorId, id));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @RequestBody @Valid BpApprovalCreateUpdateCommand command){
        try {
            return ResponseUtils.handlerSuccess(biddingPackageApprovalService.create(companyId, actorId, command));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }


    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @PathVariable String id,
                                 @RequestBody @Valid BpApprovalCreateUpdateCommand command){
        try {
            return ResponseUtils.handlerSuccess(biddingPackageApprovalService.update(companyId, actorId, id, command));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @GetMapping("/bidding-package/{code}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findByBiddingPackage(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @PathVariable String code,
                                 @RequestParam(required = false) String type){
        try {
            return ResponseUtils.handlerSuccess(biddingPackageApprovalService.findByBiddingPackage
                    (companyId, actorId, code, type));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PutMapping("/{id}/change-state")
    public ResponseEntity changeState(@RequestHeader("cid") Long companyId,
                                      @RequestHeader("uid") String actorId,
                                      @PathVariable String id,
                                      @RequestBody HsStateCommand command){
        try {
            return ResponseUtils.handlerSuccess(biddingPackageApprovalService.changeState(companyId, actorId, id, command));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }
}
