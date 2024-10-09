package com.xdp.api;

import com.xdp.command.CheckListCompleteCommand;
import com.xdp.command.CheckListCreateCommand;
import com.xdp.command.RemindJobCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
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
@RequestMapping("/check-list")
public class CheckListApi {
    private final CheckListService checkListService;

    @GetMapping("")
    @ActionMapping(action = {EBidPermission.ADMIN, EBidPermission.SELF_CHECK})
    public ResponseEntity list(@RequestHeader("cid") Long cid,
                               @RequestHeader("uid") String uid,
                               Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(checkListService.list(cid, uid, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody CheckListCreateCommand payload) {
        try {
            return ResponseUtils.handlerSuccess(checkListService.create(cid, uid, payload));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/assigned")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity assigned(@RequestHeader("cid") Long cid,
                                   @RequestHeader("uid") String uid,
                                   @RequestParam(required = false) List<String> states,
                                   @RequestParam(required = false) List<String> biddingPackageCode,
                                   @RequestParam(required = false) List<String> prNumber,
                                   @RequestParam(required = false) Map<String, Object> params,
                                   Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(checkListService.assigned(cid, uid, states, biddingPackageCode, prNumber,
                    params, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/assigned/sum")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity assignedSum(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @RequestParam(required = false) List<String> states) {
        try {
            return ResponseUtils.handlerSuccess(checkListService.assignedSum(cid, uid, states));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/checking")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity checking(@RequestHeader("cid") Long cid,
                                   @RequestHeader("uid") String uid,
                                   @RequestBody CheckListCompleteCommand payload) {
        try {
            return ResponseUtils.handlerSuccess(checkListService.checkingItem(cid, uid, payload));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/create-remind-job")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity createRemindJob(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @RequestBody RemindJobCommand payload) {
        try {
            return ResponseUtils.handlerSuccess(checkListService.createRemindJob(
                    cid, payload.getId(), payload.getCurrentExecuteDate(), payload));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
