package com.xdp.api;

import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BiddingPackageQuotationService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bidding-package")
public class BiddingPackageQuotationApi {
    private final BiddingPackageQuotationService biddingPackageQuotationService;

    @GetMapping("/{code}/determine-adjust-quotation")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity determineAdjustPrice(@RequestHeader(value = "cid") Long companyId,
                                               @RequestHeader(value = "uid") String userId,
                                               @PathVariable("code") String biddingPackageCode,
                                               @RequestParam(required = false, defaultValue = "0") String reOffer,
                                               @RequestParam(required = false, defaultValue = "0") String biddingVersion) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageQuotationService.determineAdjustPrice
                    (companyId, biddingPackageCode, reOffer, biddingVersion));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/{code}/quotation-items")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findQuotationOfItems(@RequestHeader(value = "cid") Long companyId,
                                               @RequestHeader(value = "uid") String userId,
                                               @PathVariable("code") String biddingPackageCode,
                                               @RequestParam(required = false, defaultValue = "0") String reOffer,
                                               @RequestParam String type) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageQuotationService.findQuotationOfItems(companyId, biddingPackageCode, type, reOffer));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
