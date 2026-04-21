package com.xdp.api;

import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.*;
import com.xdp.service.ERPTermService;
import com.xdp.service.UnitTypeService;
import com.xdp.service.VendorMDService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/vendor-md-service")
public class VendorUserMDServiceApi extends BaseApi<VendorMDServiceModel, String> {
    private final VendorMDService vendorMDService;
    @Autowired
    private ERPTermService erpTermService;

    @Autowired
    private UnitTypeService unitTypeService;

    public VendorUserMDServiceApi(VendorMDService service) {
        super(service);
        this.vendorMDService = service;
    }

    @GetMapping(value = "/getvendorlist")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByVendor(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid) {
        try {
            CompletableFuture<List<VendorMDServiceModel>> vendorFuture =
                    CompletableFuture.supplyAsync(() -> vendorMDService.getByCompanyId(cid));

            CompletableFuture<List<ERPTermModel>> termFuture =
                    CompletableFuture.supplyAsync(() -> erpTermService.getByCompanyId(cid));

            CompletableFuture<List<CurrencyModel>> currencyFuture =
                    CompletableFuture.supplyAsync(() -> unitTypeService.getUnitList());

            CompletableFuture.allOf(vendorFuture, termFuture, currencyFuture).join();

            GetInforToPaymentProposal getInforToPaymentProposal = new GetInforToPaymentProposal();
            getInforToPaymentProposal.setVendorList(vendorFuture.join());
            getInforToPaymentProposal.setErpTermModelList(termFuture.join());
            getInforToPaymentProposal.setUnitTypeList(currencyFuture.join());

            return ResponseUtils.handlerSuccess(getInforToPaymentProposal);
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
