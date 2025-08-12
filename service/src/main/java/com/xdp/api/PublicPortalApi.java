package com.xdp.api;

import com.xdp.dto.VendorPrequalificationFormDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BiddingPackageService;
import com.xdp.service.VendorPrequalificationFormService;
import com.xdp.service.VspPartService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/public")
public class PublicPortalApi {
    private final BiddingPackageService biddingPackageService;
    private final VspPartService vspPartService;
    private final VendorPrequalificationFormService service;

    @GetMapping("/bidding-package/{code}/interested-by-vendor/{vendorCode}")
    @ActionMapping(action = {EBidPermission.PUBLIC})
    public ResponseEntity filterInterestedBiddingPackage(@RequestHeader("cid") Long companyId,
                                                         @RequestHeader("uid") String userId,
                                                         @PathVariable("code") String biddingPackageCode,
                                                         @RequestParam(required = false) String email,
                                                         @PathVariable String vendorCode) {
        return ResponseUtils.handlerSuccess(biddingPackageService.filterInterestedBiddingPackage(companyId, biddingPackageCode, vendorCode, email));
    }

    @GetMapping("/vendor-selection-plan/bidding/{id}/part-items")
    @ActionMapping(action = {EBidPermission.PUBLIC})
    public ResponseEntity getItemsByBiddingCode(@RequestHeader("cid") Long companyId,
                                                @RequestHeader("uid") String actorId,
                                                @PathVariable String id,
                                                @RequestParam() String vendorId,
                                                @RequestParam(required = false, defaultValue = "0") String reOffer,
                                                @RequestParam(required = false) String type,
                                                @RequestParam(required = false) List<String> partCodes) {
        return ResponseUtils.handlerSuccess(vspPartService.filterItemsByBiddingCode(companyId, actorId, id, vendorId, reOffer, type, partCodes));
    }

    @PostMapping("/vendor-prequalification-form")
    @ActionMapping(action = {EBidPermission.PUBLIC})
    public ResponseEntity create(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @RequestBody VendorPrequalificationFormDto createCommand) {
        try {
            return ResponseUtils.handlerSuccess(service.create(companyId, userId, createCommand));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }



}
