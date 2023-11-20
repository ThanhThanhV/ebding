package com.xdp.api;

import com.xdp.command.BpPartCreateUpdateCommand;
import com.xdp.command.CheckListCompleteCommand;
import com.xdp.command.CheckListCreateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BpPartService;
import com.xdp.service.CheckListService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bidding-package-part")
public class BiddingPackagePartApi {
    private final BpPartService bpPartService;

    @PutMapping("/{biddingPackageCode}/change-state")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity changeState(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @PathVariable String biddingPackageCode,
                                      @RequestBody List<BpPartCreateUpdateCommand> payload) {
        try {
            return ResponseUtils.handlerSuccess(bpPartService.changeState(cid, biddingPackageCode, payload));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
