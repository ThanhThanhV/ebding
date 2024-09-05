package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.command.HandleSituationVendorCommand;
import com.xdp.command.HsCreateUpdateCommand;
import com.xdp.command.HsStateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.HandleSituationLetterService;
import com.xdp.service.HandleSituationVendorService;
import com.xdp.utils.constant.EBidPermission;
import com.xdp.utils.enums.HsStateEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/handle-situation-vendor")
public class HandleSituationVendorApi {
    private final HandleSituationVendorService handleSituationVendorService;

    @PostMapping("/{id}/sent")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateSendState(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @PathVariable String id) {
        try {
            String state = HsStateEnum.SENT.getValue();
            return ResponseUtils.handlerSuccess(handleSituationVendorService.updateSendState(companyId, actorId, id, state));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }
}
