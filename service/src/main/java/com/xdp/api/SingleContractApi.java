package com.xdp.api;

import com.xdp.command.PoReceiveCommand;
import com.xdp.command.SingleContractCommand;
import com.xdp.command.SingleContractFilterCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.SingleContract;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.DeploymentTeamRepository;
import com.xdp.service.EventService;
import com.xdp.service.PolicyAndDeployService;
import com.xdp.service.SingleContractService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/single-contract")
public class SingleContractApi extends BaseApi<SingleContract, String> {
    private final SingleContractService service;

    @Value("${nspace.application:bidding-service}")
    public String applicationName;

    public SingleContractApi(SingleContractService service, PolicyAndDeployService _policyAndDeployService, BiddingPackageRepository biddingPackageRepository, DeploymentTeamRepository deploymentTeamRepository, EventService eventService) {
        super(service);
        this.service = service;
    }

    @PostMapping(value = "/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createContract(@RequestHeader("uid") String userId,
                                         @RequestHeader("cid") Long companyId,
                                         @RequestBody SingleContractCommand command) {
        try {
            return ResponseUtils.handlerSuccess(service.createContract(companyId, userId, command));
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @PutMapping(value = "/update/{contractId}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateContract(@RequestHeader("uid") String userId,
                                         @RequestHeader("cid") Long companyId,
                                         @PathVariable("contractId") String contractId,
                                         @RequestBody SingleContractCommand command) {
        try {
            return ResponseUtils.handlerSuccess(service.updateContract(companyId, userId, contractId, command));
        } catch (Exception var5) {
            return ResponseUtils.handlerException(var5);
        }
    }

    @PostMapping(value = "/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("uid") String userId,
                                 @RequestHeader("cid") Long companyId,
                                 @RequestBody SingleContractFilterCommand command,
                                 Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(service.findAll(companyId, userId, command, pageable));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "/{contractId}/find")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("uid") String userId,
                                  @RequestHeader("cid") Long companyId,
                                  @PathVariable("contractId") String contractId) {
        try {
            return ResponseUtils.handlerSuccess(service.findById(companyId, userId, contractId));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "/{biddingCode}/contract-type")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getListContractType(@RequestHeader("uid") String userId,
                                              @RequestHeader("cid") Long companyId,
                                              @PathVariable("biddingCode") String biddingCode) {
        try {
            return ResponseUtils.handlerSuccess(service.getListContractType(companyId, userId, biddingCode));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping(value = "/{biddingCode}/part-remain")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity checkBiddingDto(@RequestHeader("uid") String userId,
                                          @RequestHeader("cid") Long companyId,
                                          @RequestParam(required = false, defaultValue = "0") String vendorCode,
                                          @PathVariable("biddingCode") String biddingCode) {
        try {
            return ResponseUtils.handlerSuccess(service.checkBiddingDto(companyId, userId, biddingCode, vendorCode));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/change-state/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity test(@RequestHeader("cid") Long companyId,
                               @RequestHeader("uid") String userId,
                               @RequestParam() String state,
                               @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(service.changeState(companyId, userId, id, state));
    }

    @PostMapping(value = "/{id}/sync-po")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity sync(@RequestHeader("uid") String userId,
                               @RequestHeader("cid") Long companyId,
                               @PathVariable("id") String id) {
        try {

            return ResponseUtils.handlerSuccess(service.integratePO(companyId, userId, id));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/receive-poNumber")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity recievePONumber(@RequestHeader("uid") String userId,
                                          @RequestHeader("cid") Long companyId,
                                          @RequestBody() PoReceiveCommand command) {
        try {
            service.recievePONumber(companyId, userId, command);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @DeleteMapping(value = "/{id}/delete")
    @ActionMapping(action = {EBidPermission.DELETE, EBidPermission.ADMIN})
    public ResponseEntity delete(@RequestHeader("uid") String userId,
                                 @RequestHeader("cid") Long companyId,
                                 @PathVariable("id") String id) {
        try {
            service.delete(companyId, userId, id);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "confirm/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity confirm(@RequestHeader("uid") String userId,
                                  @RequestHeader("cid") Long companyId,
                                  @PathVariable("id") String id) {
        try {
            service.confirm(companyId, userId, id);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping(value = "/{id}/{code}/sync-po-confirm")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity syncPoConfirm(@RequestHeader("uid") String userId,
                                        @RequestHeader("cid") Long companyId,
                                        @PathVariable("id") String id,
                                        @PathVariable("code") String code) {
        try {
            service.syncPoConfirm(companyId, userId, id, code);
            return ResponseUtils.handlerSuccess();
        }catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }
}
