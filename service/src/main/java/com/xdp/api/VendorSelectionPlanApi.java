package com.xdp.api;

import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.VendorSelectionPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/vendor-selection-plan")
public class VendorSelectionPlanApi {
    private final VendorSelectionPlanService vendorSelectionPlanService;

    @GetMapping
    public ResponseEntity filter(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @RequestParam(required = false) String query,
                                 @RequestParam(required = false) List<String> state,
                                 @RequestParam(required = false) List<String> biddingType,
                                 @RequestParam(required = false) List<String> vendorSelectionMethod,
                                 @RequestParam(required = false) List<String> contractType,
                                 Pageable pageable){
        return ResponseUtils.handlerSuccess(vendorSelectionPlanService.filter
                (companyId, userId, query, state, biddingType, vendorSelectionMethod, contractType, pageable));
    }
}
