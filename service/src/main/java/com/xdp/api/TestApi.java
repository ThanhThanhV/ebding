package com.xdp.api;

import com.xdp.command.EmailSendCommand;
import com.xdp.command.SmbFileCommand;
import com.xdp.command.SmbFolderCommand;
import com.xdp.ebiddinglib.command.MailTemplateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.MoveJoinBriefService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequiredArgsConstructor
@RequestMapping("/smb")
public class TestApi {
    private final MoveJoinBriefService moveJoinBriefService;

    @PostMapping("/move")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity moveFileAndGrand(@RequestHeader("cid") Long cid,
                                           @RequestHeader("uid") String uid,
                                           @RequestBody SmbFileCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(moveJoinBriefService.moveFileAndGrand(cid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/info")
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

    @PostMapping("/grand/file")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity updateFileGrand(@RequestHeader("cid") Long cid,
                                  @RequestHeader("uid") String uid,
                                  @RequestBody SmbFileCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(moveJoinBriefService.updateFileGrand(cid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/grand/folder")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity updateFolderGrand(@RequestHeader("cid") Long cid,
                                  @RequestHeader("uid") String uid,
                                  @RequestBody SmbFolderCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(moveJoinBriefService.updateFolderGrand(cid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
