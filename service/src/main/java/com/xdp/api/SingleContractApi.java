package com.xdp.api;

import com.xdp.command.PoReceiveCommand;
import com.xdp.command.SingleContractCommand;
import com.xdp.command.SingleContractFilterCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.SingleContract;
import com.xdp.policy.utils.Permission;
import com.xdp.repository.BiddingPackageRepository;
import com.xdp.repository.DeploymentTeamRepository;
import com.xdp.service.EventService;
import com.xdp.service.PolicyAndDeployService;
import com.xdp.service.SingleContractService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/single-contract")
public class    SingleContractApi extends BaseApi<SingleContract, String> {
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
                                         @PathVariable("contractId") Long contractId,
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
                                  @PathVariable("contractId") Long contractId) {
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
                               @PathVariable("id") Long id) {
        return ResponseUtils.handlerSuccess(service.changeState(companyId, userId, id, state));
    }

    @PostMapping(value = "/{id}/sync-po")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity sync(@RequestHeader("uid") String userId,
                               @RequestHeader("cid") Long companyId,
                               @PathVariable("id") Long id) {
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
                                  @PathVariable("id") Long id) {
        try {
            service.confirm(companyId, userId, id);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-approve")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncApprove(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            service.syncApprove(cid, uid, request);
            service.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                service.checkLogError(request.toString() , ex.toString());
            } else {
                service.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-reject")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncReject(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            service.syncReject(cid, uid, request);
            service.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                service.checkLogError(request.toString() , ex.toString());
            } else {
                service.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);

        }
    }

    @PostMapping("/sync-waiting")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncWaiting(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            service.syncWaiting(cid, uid, request);
            service.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                service.checkLogError(request.toString() , ex.toString());
            } else {
                service.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-cancel")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncCancel(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            service.syncCancel(cid, uid, request);
            service.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            service.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-awaiting-contract-signature")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncAwaitingContractirSignature(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            service.syncAwaitingContractSignature(cid, uid, request);
            service.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            service.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-contractor-return")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncContractorReturn(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            service.syncContractorReturn(cid, uid, request);
            service.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            service.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-contractor-sign")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncContractorSign(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            service.syncContractorSign(cid, uid, request);
            service.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            service.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-draft")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncDraft(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            service.syncDraft(cid, uid, request);
            service.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            service.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-process")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncProcess(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            service.syncProcess(cid, uid, request);
            service.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            service.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/sync-liquidation")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncLiquidation(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            service.syncLiquidation(cid, uid, request);
            service.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            service.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }

}
