package com.xdp.api;

import com.xdp.command.BiddingPackageVendorCreateCommand;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.BiddingPackageVendor;
import com.xdp.service.BiddingPackageVendorService;
import com.xdp.utils.ValidList;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/bidding-package-vendor")
public class BiddingPackageVendorApi extends BaseApi<BiddingPackageVendor, String> {

    private final BiddingPackageVendorService biddingPackageVendorService;

    public BiddingPackageVendorApi(BiddingPackageVendorService service) {
        super(service);
        this.biddingPackageVendorService = service;
    }

    @PostMapping(value = "/create")
    public ResponseEntity create(@RequestHeader("uid") String userId,
                                         @RequestHeader("cid") Long companyId,
                                         @RequestBody @Valid BiddingPackageVendorCreateCommand payload) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageVendorService.create2(payload, userId, companyId), this.defaultDto);
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @PostMapping(value = "/update_or_create")
    public ResponseEntity create(@RequestHeader("uid") String userId,
                                 @RequestHeader("cid") Long companyId,
                                 @RequestBody @Valid ValidList< BiddingPackageVendorCreateCommand> payloads) {
        try {
            return ResponseUtils.handlerSuccess(
                    biddingPackageVendorService.bulkUpdateOrCreate(payloads, userId, companyId), this.defaultDto);
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @GetMapping("/{bpCode}/list")
    public ResponseEntity filterVendorByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                       @PathVariable("bpCode") String biddingPackageCode,
                                                       Pageable pageable){
        return ResponseUtils.handlerSuccess(
                biddingPackageVendorService.findByBiddingPackage(companyId, biddingPackageCode, pageable)
        );
    }
}
