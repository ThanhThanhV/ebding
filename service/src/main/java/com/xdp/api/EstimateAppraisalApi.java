package com.xdp.api;

import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EstimateAppraisalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/estimate-appraisal")
public class EstimateAppraisalApi {
    private final EstimateAppraisalService estimateAppraisalService;

    @GetMapping("/purchase-requisition/{prNumber}")
    public ResponseEntity findByPrNumber(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @PathVariable String prNumber){
        return ResponseUtils.handlerSuccess(estimateAppraisalService.findByPrNumber(companyId, actorId, prNumber));
    }
}
