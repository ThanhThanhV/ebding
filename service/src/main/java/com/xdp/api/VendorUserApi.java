package com.xdp.api;

import com.xdp.lib.api.BaseApi;
import com.xdp.model.VendorUser;
import com.xdp.service.VendorUserService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vendor-user")
public class VendorUserApi extends BaseApi<VendorUser, String> {
    private final VendorUserService vendorUserService;

    public VendorUserApi(VendorUserService service) {
        super(service);
        this.vendorUserService = service;
    }
}
