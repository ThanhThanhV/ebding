package com.xdp.api;

import com.xdp.command.ShareCreateCommand;
import com.xdp.command.ShareCreatesCommand;
import com.xdp.command.StateCreateCommand;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.Share;
import com.xdp.service.ShareService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/share")
public class ShareApi extends BaseApi<Share, String> {

    public final ShareService service;

    public ShareApi(ShareService service) {
        super(service);
        this.service = service;
    }

    @PostMapping("/update_or_create")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity updateOrCreate(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @RequestBody ShareCreateCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(service.updateOrCreate(cid, uid, cmd));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }

    }

    @PostMapping("/grant-data")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity grantData(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @RequestBody ShareCreatesCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(service.grantData(cid, uid, cmd));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }

    }

}
