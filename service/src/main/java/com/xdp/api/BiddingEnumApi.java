package com.xdp.api;

import com.xdp.dto.BiddingEnumDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bidding-enum")
public class BiddingEnumApi {

    @GetMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long cid,
                                 @RequestParam(name = "props", defaultValue = "all") String pops) {

        return ResponseUtils.handlerSuccess(BiddingEnumDto.convert(pops));
    }
}
