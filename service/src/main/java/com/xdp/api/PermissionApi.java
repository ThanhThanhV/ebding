package com.xdp.api;

import com.xdp.command.SmbFileCommand;
import com.xdp.command.SmbFolderCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.MoveJoinBriefService;
import com.xdp.service.PermissionService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/permission")
public class PermissionApi {
    private final PermissionService permissionService;

    @GetMapping("/list")
    @ActionMapping(action = {EBidPermission.ADMIN, EBidPermission.SELF_CHECK})
    public ResponseEntity list(@RequestHeader("cid") Long cid,
                               @RequestHeader("uid") String uid) {
        try {
            return ResponseUtils.handlerSuccess(permissionService.list(cid, uid));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity updateOrCreate(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody byte[] payload) {
        try {
            return ResponseUtils.handlerSuccess(permissionService.updateOrCreate(cid, uid, payload));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/check")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity check(@RequestHeader("cid") Long cid,
                                @RequestHeader("uid") String uid) {
        try {
            return ResponseUtils.handlerSuccess(permissionService.check(cid, uid));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/grant-for-me")
    @ActionMapping(action = {EBidPermission.PUBLIC})
    public ResponseEntity grantForMe(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @RequestParam Map<String, String> condition) {
        try {
            return ResponseUtils.handlerSuccess(permissionService.grantForMe(cid, uid, condition));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/grant-for-me/by-ref/{refType}")
    @ActionMapping(action = {EBidPermission.PUBLIC})
    public ResponseEntity grantForMe(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @PathVariable("refType") String refType) {
        try {
            return ResponseUtils.handlerSuccess(permissionService.getScopeByRef(cid, uid, refType));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
