package com.xdp.api;

import com.xdp.command.EventTestCommand;
import com.xdp.command.SystemConfigCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EventService;
import com.xdp.service.SystemConfigService;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/system-config")
public class SystemConfigApi {
    private final SystemConfigService systemConfigService;

    @GetMapping("")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity sendTest(@RequestHeader("cid") Long companyId,
                                   @RequestHeader("uid") String uid) {
        return ResponseUtils.handlerSuccess(systemConfigService.getData(companyId, uid, Constants.SYSTEM_CONFIG_COMPANY));
    }

    @GetMapping("get-by-type")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByType(@RequestHeader("cid") Long companyId,
                                   @RequestHeader("uid") String uid,
                                    @RequestParam("type") String type) {
        return ResponseUtils.handlerSuccess(systemConfigService.getData(companyId, uid, type));
    }

    @GetMapping("/get-by-id/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getTemplateNotice(@RequestHeader("cid") Long companyId,
                                            @RequestHeader("uid") String uid,
                                            @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(systemConfigService.getTemplateNotice(companyId, uid, id));
    }

    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createTemplateNotice(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String uid,
                                               @RequestBody SystemConfigCommand command) {
        return ResponseUtils.handlerSuccess(systemConfigService.createTemplateNotice(companyId, uid, command));
    }

    @PutMapping("/update/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateTemplateNotice(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String uid,
                                               @PathVariable("id") String id,
                                               @RequestBody SystemConfigCommand command) {
        return ResponseUtils.handlerSuccess(systemConfigService.updateTemplateNotice(companyId, uid, id, command));
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.DELETE, EBidPermission.ADMIN})
    public ResponseEntity deleteTemplateNotice(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String uid,
                                               @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(systemConfigService.deleteTemplateNotice(companyId, uid, id));
    }

    @GetMapping("/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterTemplateNotice(@RequestHeader("cid") Long companyId,
                                               @RequestHeader("uid") String uid,
                                               @RequestParam(required = false) String letter,
                                               Pageable pageable) {
        return ResponseUtils.handlerSuccess(systemConfigService.filterTemplateNotice(companyId, uid, letter, pageable));
    }

    @PostMapping("/update-or-create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity updateOrCreate(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String uid,
                                         @RequestBody SystemConfigCommand command) {
        return ResponseUtils.handlerSuccess(systemConfigService.createOrUpdate(companyId, uid, command));
    }

    @GetMapping("/get-switch-tenant")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity getSwitchTenant(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String uid) {
        return ResponseUtils.handlerSuccess(systemConfigService.getSourceCompanyConfig(companyId, uid));
    }
}
