package com.xdp.api;

import com.xdp.command.PortalCreateUserCommand;
import com.xdp.command.VendorUserUpdatePassword;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.VendorUser;
import com.xdp.service.VendorUserService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/vendor-user")
public class VendorUserApi extends BaseApi<VendorUser, String> {
    private final VendorUserService vendorUserService;

    public VendorUserApi(VendorUserService service) {
        super(service);
        this.vendorUserService = service;
    }

    @GetMapping(value = "/get-by-vendor/{vendorCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByVendor(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @PathVariable("vendorCode") String vendorCode)
    {
        try {
            return ResponseUtils.handlerSuccess(vendorUserService.getByVendor(cid, uid, vendorCode));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createUser(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                     @RequestBody @Valid PortalCreateUserCommand cmd)
    {
        try {
            return ResponseUtils.handlerSuccess(vendorUserService.createUser(cid, uid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/create-new")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createUserAndGrant(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @RequestBody @Valid PortalCreateUserCommand cmd)
    {
        try {
            return ResponseUtils.handlerSuccess(vendorUserService.createUserAndGrant(cid, uid, cmd));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "/get-by-user/{portalUserId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByUser(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @PathVariable("portalUserId") String portalUserId)
    {
        try {
            return ResponseUtils.handlerSuccess(vendorUserService.getByUser(cid, uid, portalUserId));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PutMapping("/update-password")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updatePassword(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @RequestBody @Valid VendorUserUpdatePassword command){
        try{
            return ResponseUtils.handlerSuccess(vendorUserService.updatePassword(companyId, actorId, command));
        }catch (Exception ex){
            return ResponseUtils.handlerException(ex);
        }
    }
}
