package com.xdp.api;

import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.ObjectAssign;
import com.xdp.service.ObjectAssignService;
import com.xdp.service.PermissionService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/object-assign")
public class ObjectAssignApi {
    private final ObjectAssignService objectAssignService;

    @GetMapping("")
    @ActionMapping(action = {EBidPermission.ADMIN, EBidPermission.SELF_CHECK})
    public ResponseEntity list(@RequestHeader("cid") Long cid,
                               @RequestHeader("uid") String uid,
                               Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(objectAssignService.list(cid, uid, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody byte[] payload) {
        try {
            return ResponseUtils.handlerSuccess(objectAssignService.create(cid, uid, payload));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/create_or_update")
    @ActionMapping(action = {EBidPermission.ADMIN, EBidPermission.SELF_CHECK})
    public ResponseEntity createOrUpdate(@RequestHeader("cid") Long cid,
                                         @RequestHeader("uid") String uid,
                                         @RequestBody byte[] payload) {
        try {
            return ResponseUtils.handlerSuccess(objectAssignService.createOrUpdate(cid, uid, payload));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/filter")
    @ActionMapping(action = {EBidPermission.ADMIN, EBidPermission.SELF_CHECK})
    public ResponseEntity filter(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestParam String refType,
                                 @RequestParam String refId) {
        try {
            return ResponseUtils.handlerSuccess(objectAssignService.filter(cid, uid, refType, refId));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

}
