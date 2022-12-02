package com.xdp.api;

import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.RequestForQuotationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/request-for-quotation")
public class RequestForQuotationApi {
    private final RequestForQuotationService requestForQuotationService;

    @GetMapping("/purchase-requisition/{prNumber}")
    public ResponseEntity filterByPR(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String uid,
                                     @PathVariable("prNumber") String prNumber, @RequestParam(required = false) String state,
                                     @RequestParam(required = false) String query, Pageable pageable){
        return ResponseUtils.handlerSuccess(requestForQuotationService.filterByPR(companyId, uid, query, prNumber, state, pageable));
    }
}
