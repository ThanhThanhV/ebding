package com.xdp.api;

import com.xdp.command.EmailSendCommand;
import com.xdp.command.SmbFileCommand;
import com.xdp.command.SmbFolderCommand;
import com.xdp.ebiddinglib.command.MailTemplateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.MoveJoinBriefService;
import com.xdp.service.PermissionService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequiredArgsConstructor
@RequestMapping("/test")
public class TestApi {
    private final MoveJoinBriefService moveJoinBriefService;
    private final PermissionService permissionService;

    @PostMapping("/smb/move")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity moveFileAndGrand(@RequestHeader("cid") Long cid,
                                           @RequestHeader("uid") String uid,
                                           @RequestParam(required = false) String biddingPackageCode,
                                           @RequestBody SmbFileCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(moveJoinBriefService.moveFileAndGrand(cid, cmd, biddingPackageCode));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/smb/info")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity getInfo(@RequestHeader("cid") Long cid,
                                  @RequestHeader("uid") String uid,
                                  @RequestBody SmbFileCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(moveJoinBriefService.getInfo(cid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/smb/grand/file")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity updateFileGrand(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @RequestParam(required = false) String biddingPackageCode,
                                          @RequestBody SmbFileCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(moveJoinBriefService.updateFileGrand(cid, cmd, biddingPackageCode));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/smb/grand/folder")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity updateFolderGrand(@RequestHeader("cid") Long cid,
                                            @RequestHeader("uid") String uid,
                                            @RequestParam(required = false) String biddingPackageCode,
                                            @RequestBody SmbFolderCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(moveJoinBriefService.updateFolderGrand(cid, cmd, biddingPackageCode));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

//    @PostMapping("/permission")
//    @ActionMapping(action = {EBidPermission.ADMIN})
//    public ResponseEntity permission(@RequestHeader("cid") Long cid,
//                                     @RequestHeader("uid") String uid) {
//        try {
//            return ResponseUtils.handlerSuccess(permissionService.permission(cid, uid));
//        } catch (Exception ex) {
//            return ResponseUtils.handlerException(ex);
//        }
//    }
}
