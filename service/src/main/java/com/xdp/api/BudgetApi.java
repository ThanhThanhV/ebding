package com.xdp.api;

import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BpApprovalVendorService;
import com.xdp.service.BudgetService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/budget")
public class BudgetApi {

    private final BudgetService budgetService;

    @GetMapping("/get-all")
    @ActionMapping(action = {EBidPermission.ADMIN, EBidPermission.SELF_CHECK})
    public ResponseEntity getAll(@RequestHeader("cid") Long cid,
                               @RequestHeader("uid") String uid,
                               Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(budgetService.getAll(cid, uid));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

}
