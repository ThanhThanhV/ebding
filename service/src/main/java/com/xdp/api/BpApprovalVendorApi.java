package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BpApprovalVendorService;
import com.xdp.service.HandleSituationVendorService;
import com.xdp.utils.constant.EBidPermission;
import com.xdp.utils.enums.BpApprovalVendorStateEnum;
import com.xdp.utils.enums.HsStateEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bp-approval-vendor")
public class BpApprovalVendorApi {
    private final BpApprovalVendorService bpApprovalVendorService;

    @PostMapping("/{id}/sent")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateSendState(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @PathVariable String id) {
        try {
            String state = BpApprovalVendorStateEnum.SENT.getValue();
            return ResponseUtils.handlerSuccess(bpApprovalVendorService.updateSendState(companyId, actorId, id, state));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
