package com.xdp.api;

import com.xdp.dto.VendorPrequalificationFormDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.VendorPrequalificationFormService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/vendor-prequalification-form")
public class VendorPrequalificationFormApi {

    private final VendorPrequalificationFormService service;

    @PostMapping()
    @ActionMapping(action = {EBidPermission.PUBLIC, EBidPermission.PUBLIC})
    public ResponseEntity create(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @RequestBody VendorPrequalificationFormDto createCommand) {
        try {
            return ResponseUtils.handlerSuccess(service.create(companyId, userId, createCommand));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @GetMapping()
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAll(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(service.getAll(companyId, userId, pageable));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAll(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @PathVariable("id") Long id) {
        try {
            return ResponseUtils.handlerSuccess(service.findOne(companyId, userId, id));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @RequestBody VendorPrequalificationFormDto request,
                                 @PathVariable("id") Long id) {
        try {
            return ResponseUtils.handlerSuccess(service.update(companyId, userId, request, id));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }
}
