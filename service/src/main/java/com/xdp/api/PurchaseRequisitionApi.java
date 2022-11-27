package com.xdp.api;

import com.xdp.command.PurchaseRequisitionCriteria;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.PurchaseRequisitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/purchase-requisition")
public class PurchaseRequisitionApi {
    private final PurchaseRequisitionService purchaseRequisitionService;

    @GetMapping()
    public ResponseEntity filter(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String uid,
                                 PurchaseRequisitionCriteria purchaseRequisitionCriteria, Pageable pageable) {
        return ResponseUtils.handlerSuccess(purchaseRequisitionService.filter(companyId, uid, purchaseRequisitionCriteria, pageable));
    }
}
