package com.xdp.api;

import com.xdp.command.EmailSendCommand;
import com.xdp.command.SmbFileCommand;
import com.xdp.command.SmbFolderCommand;
import com.xdp.ebiddinglib.command.MailTemplateCommand;
import com.xdp.kafka.KafkaSendHandle;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.*;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/test")
public class TestApi {
    @Autowired
    private MoveJoinBriefService moveJoinBriefService;
    @Autowired
    private PermissionService permissionService;
    @Autowired
    private TestService testService;
    @Autowired
    private PushToSap pushToSap;
    @Autowired
    private KafkaSendHandle kafkaSendHandle;
//    @Autowired
//    private DispatchService dispatchService;

    @PostMapping("/smb/move")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity moveFileAndGrant(@RequestHeader("cid") Long cid,
                                           @RequestHeader("uid") String uid,
                                           @RequestParam(required = false) String biddingPackageCode,
                                           @RequestBody SmbFileCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(moveJoinBriefService.moveFileAndGrant(cid, cmd, biddingPackageCode));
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

    @PostMapping("/smb/grant/file")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity updateFileGrant(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @RequestParam(required = false) String biddingPackageCode,
                                          @RequestBody SmbFileCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(moveJoinBriefService.updateFileGrant(cid, cmd, biddingPackageCode));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/smb/grant/folder")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity updateFolderGrant(@RequestHeader("cid") Long cid,
                                            @RequestHeader("uid") String uid,
                                            @RequestParam(required = false) String biddingPackageCode,
                                            @RequestBody SmbFolderCommand cmd) {
        try {
            return ResponseUtils.handlerSuccess(moveJoinBriefService.updateFolderGrant(cid, cmd, biddingPackageCode));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/round/number")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity permission(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid) {
        try {
            return ResponseUtils.handlerSuccess(testService.round(cid, uid));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/budget")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity budget(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody EventRequest<Map<String, Object>> request) {
        try {
            return ResponseUtils.handlerSuccess(testService.testBudgetSyncData(request));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/send-kafka")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity sendkafka(@RequestHeader("cid") Long cid,
                                    @RequestHeader("uid") String uid,
                                    @RequestBody Object request) {
        try {
            return ResponseUtils.handlerSuccess(kafkaSendHandle.send(cid, uid, request, "test-sync-budget-bpc"));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

//    @GetMapping("/detail-attachment")
//    @ActionMapping(action = {EBidPermission.ADMIN})
//    public ResponseEntity callBpc(@RequestHeader("cid") Long cid,
//                                  @RequestHeader("uid") String uid) {
//        try {
//            dispatchService.getDetailAttachByAttachmentId(cid, uid);
//            return ResponseUtils.handlerSuccess();
//        } catch (Exception ex) {
//            return ResponseUtils.handlerException(ex);
//        }
//    }
}
