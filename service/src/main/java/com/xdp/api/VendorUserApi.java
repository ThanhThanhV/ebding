package com.xdp.api;

import com.xdp.command.PortalCreateUserCommand;
import com.xdp.command.VendorUserUpdatePassword;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.VendorUser;
import com.xdp.service.VendorUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/vendor-user")
public class VendorUserApi extends BaseApi<VendorUser, String> {
    private final VendorUserService vendorUserService;

    public VendorUserApi(VendorUserService service) {
        super(service);
        this.vendorUserService = service;
    }

    @GetMapping(value = "/get-by-vendor/{vendorCode}")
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

    @GetMapping(value = "/get-by-user/{portalUserId}")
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
