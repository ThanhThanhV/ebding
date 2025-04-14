package com.xdp.api;

import com.xdp.dto.EvaluationVendorProcessDto;
import com.xdp.dto.EvaluationVendorProcessSearchDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EvaluationVendorProcessService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/evaluation-vendor-process")
public class EvaluationVendorProcessApi {

    private final EvaluationVendorProcessService service;

    @PostMapping()
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity create(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @RequestBody EvaluationVendorProcessDto payload
    ) throws Exception {
        return ResponseUtils.handlerSuccess(service.create(payload, cid, uid));
    }

//    @GetMapping("/{id}")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity getDetail(
//            @RequestHeader("cid") Long cid,
//            @RequestHeader("uid") String uid,
//            @PathVariable("id") Long id
//    ) {
//        return ResponseUtils.handlerSuccess(service.detail(id, cid, uid));
//    }
//
//    @PutMapping("/{id}")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity update(
//            @RequestHeader("uid") String uid,
//            @RequestHeader("cid") Long cid,
//            @RequestBody EvaluationVendorProcessDto payload,
//            @PathVariable("id") Long id
//    ) throws Exception {
//        return ResponseUtils.handlerSuccess(service.update(id, payload, cid, uid));
//    }

    @PostMapping("/search")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity search(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestBody EvaluationVendorProcessSearchDto searchDto,
            Pageable pageable
    ) {
        return ResponseUtils.handlerSuccess(service.search(searchDto, cid, uid, pageable));
    }

//    @DeleteMapping("/{id}")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity delete(
//            @RequestHeader("uid") String uid,
//            @RequestHeader("cid") Long cid,
//            @PathVariable("id") Long id
//    ) throws Exception {
//        return ResponseUtils.handlerSuccess(service.delete(id, uid, cid));
//    }
}
