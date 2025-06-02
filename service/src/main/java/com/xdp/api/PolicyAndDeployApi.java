//package com.xdp.api;
//
//import com.xdp.dto.PolicyAndDeploySearchDto;
//import com.xdp.ebidding.response.EbiddingResponse;
//import com.xdp.command.PolicyAndDeployCreateCommand;
//import com.xdp.command.PolicyAndDeployUpdateCommand;
//import com.xdp.lib.annotation.ActionMapping;
//import com.xdp.lib.api.BaseApi;
//import com.xdp.lib.utils.ResponseUtils;
//import com.xdp.model.PolicyAndDeploy;
//import com.xdp.policy.utils.Permission;
//import com.xdp.service.PolicyAndDeployService;
//import com.xdp.utils.constant.EBidPermission;
//import io.swagger.v3.oas.annotations.Parameter;
//import io.swagger.v3.oas.annotations.enums.ParameterIn;
//import io.swagger.v3.oas.annotations.media.Schema;
//import org.springframework.data.domain.Pageable;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//import java.util.Map;
//
//@RestController
//@RequestMapping("/policy-deploy")
//public class PolicyAndDeployApi extends BaseApi<PolicyAndDeploy, String> {
//    private final PolicyAndDeployService policyAndDeployService;
//
//    public PolicyAndDeployApi(PolicyAndDeployService service) {
//        super(service);
//        this.policyAndDeployService = service;
//    }
//
//    @GetMapping("/get-by-id/{id}")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity getPolicyAndDeployId(@RequestHeader("cid") Long cid,
//                                               @RequestHeader("uid") String uid,
//                                               @PathVariable(value = "id") Long id) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.getPolicyAndDeployId(cid, uid, id));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @PostMapping("/create")
//    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
//    public ResponseEntity createPolicyAndDeploy(@RequestHeader("cid") Long cid,
//                                                @RequestHeader("uid") String uid,
//                                                @RequestBody PolicyAndDeployCreateCommand command) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.createPolicyAndDeploy(cid, uid, command));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @PutMapping("/update/{id}")
//    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
//    public ResponseEntity updatePolicyAndDeploy(@RequestHeader("cid") Long cid,
//                                                @RequestHeader("uid") String uid,
//                                                @PathVariable(value = "id") Long id,
//                                                @RequestBody PolicyAndDeployUpdateCommand command) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.updatePolicyAndDeploy(cid, uid, id, command));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @GetMapping("/get-by-bidding/{code}")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity getPolicyAndDeploy(@RequestHeader("cid") Long cid,
//                                             @RequestHeader("uid") String uid,
//                                             @PathVariable(value = "code") String biddingPackageCode) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.getPolicyAndDeploy(cid, uid, biddingPackageCode));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @GetMapping("/check-exist-by-type/{code}")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity checkIfExistsByType(@RequestHeader("cid") Long cid,
//                                             @RequestParam("type") String type,
//                                             @PathVariable(value = "code") String code) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.checkIfExistsByType(cid, type, code));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @PutMapping("/change-state/{id}")
//    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
//    public ResponseEntity changeStatePolicyAndDeploy(@RequestHeader("cid") Long cid,
//                                                     @RequestHeader("uid") String uid,
//                                                     @PathVariable(value = "id") Long id,
//                                                     @RequestParam() String state,
//                                                     @RequestBody(required = false) String cancelReason) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.changeStatePolicyAndDeploy(cid, uid, id, state, cancelReason));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @GetMapping("/check")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity checkCreatePolicyAndDeploy(@RequestHeader("cid") Long cid,
//                                                     @RequestHeader("uid") String uid,
//                                                     @RequestParam() String biddingType
//    ) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.checkCreatePolicyAndDeploy(cid, uid, biddingType));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @GetMapping("/get-employee")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity getEmployeeCreatePolicyAndDeploy(@RequestHeader("cid") Long cid,
//                                                           @RequestHeader("uid") String uid,
//                                                           @RequestParam(required = false) String teamCode,
//                                                           @RequestParam() String biddingId,
//                                                           @RequestParam(required = false) String biddingType
//    ) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.getEmployeePolicyAndDeploy(cid, uid, biddingId, teamCode, biddingType));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @GetMapping("/employee/code")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity getEmployeeByCodePolicyAndDeploy(@RequestHeader("cid") Long cid,
//                                                           @RequestHeader("uid") String uid,
//                                                           @RequestParam(required = false) String teamCode,
//                                                           @RequestParam() String biddingId
//    ) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.getAllByTeamCode(cid, uid, biddingId, teamCode));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @PostMapping("/add-adjust")
//    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
//    public ResponseEntity addOrAdjustPolicyAndDeploy(@RequestHeader("cid") Long cid,
//                                                     @RequestHeader("uid") String uid,
//                                                     @RequestParam() String action,
//                                                     @RequestBody PolicyAndDeployCreateCommand command) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.addOrAdjust(cid, uid, command.getBiddingId(), action, command));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @PostMapping("/{id}/empty-team")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity getTeamOrAdjustPolicyAndDeploy(@RequestHeader("cid") Long cid,
//                                                         @RequestHeader("uid") String uid,
//                                                         @PathVariable(value = "id") String id,
//                                                         @RequestBody List<String> prNumber) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.getTeamEmpty(cid, uid, id, prNumber));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @GetMapping("/{id}/created-team")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity getCreatedTeamOrAdjustPolicyAndDeploy(@RequestHeader("cid") Long cid,
//                                                                @RequestHeader("uid") String uid,
//                                                                @PathVariable(value = "id") String id) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.getTeamCreated(cid, uid, id));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//
//    @PostMapping("/sync-approve")
//    @ActionMapping(action = Permission.UPDATE)
//    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
//            , schema = @Schema(implementation = String.class))
//    protected ResponseEntity syncApprove(
//            @Parameter(description = "Id of Company") @RequestHeader Long cid
//            , @Parameter(description = "Id of User") @RequestHeader String uid
//            , @RequestBody Map<String, Object> request) {
//        try {
//            policyAndDeployService.syncApprove(cid, uid, request);
//            policyAndDeployService.checkLogError(request.toString() , "success");
//            return ResponseUtils.handlerSuccess();
//        } catch (Exception ex) {
//            policyAndDeployService.checkLogError(request.toString() , ex.toString());
//            return ResponseUtils.handlerException(ex);
//        }
//    }
//
//    @PostMapping("/sync-reject")
//    @ActionMapping(action = Permission.UPDATE)
//    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
//            , schema = @Schema(implementation = String.class))
//    protected ResponseEntity syncReject(
//            @Parameter(description = "Id of Company") @RequestHeader Long cid
//            , @Parameter(description = "Id of User") @RequestHeader String uid
//            , @RequestBody Map<String, Object> request) {
//        try {
//            policyAndDeployService.syncReject(cid, uid, request);
//            policyAndDeployService.checkLogError(request.toString() , "success");
//            return ResponseUtils.handlerSuccess();
//        } catch (Exception ex) {
//            policyAndDeployService.checkLogError("not data" , "not data");
//            return ResponseUtils.handlerException(ex);
//
//        }
//    }
//
//    @PostMapping("/sync-waiting")
//    @ActionMapping(action = Permission.UPDATE)
//    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
//            , schema = @Schema(implementation = String.class))
//    protected ResponseEntity syncWaiting(
//            @Parameter(description = "Id of Company") @RequestHeader Long cid
//            , @Parameter(description = "Id of User") @RequestHeader String uid
//            , @RequestBody Map<String, Object> request) {
//        try {
//            policyAndDeployService.syncWaiting(cid, uid, request);
//            policyAndDeployService.checkLogError(request.toString() , "success");
//            return ResponseUtils.handlerSuccess();
//        } catch (Exception ex) {
//            policyAndDeployService.checkLogError(request.toString() , ex.toString());
//            return ResponseUtils.handlerException(ex);
//        }
//    }
//
//    @PostMapping("/sync-cancel")
//    @ActionMapping(action = Permission.UPDATE)
//    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
//            , schema = @Schema(implementation = String.class))
//    protected ResponseEntity syncCancel(
//            @Parameter(description = "Id of Company") @RequestHeader Long cid
//            , @Parameter(description = "Id of User") @RequestHeader String uid
//            , @RequestBody Map<String, Object> request) {
//        try {
//            policyAndDeployService.syncCancel(cid, uid, request);
//            policyAndDeployService.checkLogError(request.toString() , "success");
//            return ResponseUtils.handlerSuccess();
//        } catch (Exception ex) {
//            policyAndDeployService.checkLogError(request.toString() , ex.toString());
//            return ResponseUtils.handlerException(ex);
//        }
//    }
//
//    @GetMapping("/get-by-biddingCode/{biddingCode}")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity getPolicyAndDeployId(@RequestHeader("cid") Long cid,
//                                               @RequestHeader("uid") String uid,
//                                               @PathVariable(value = "biddingCode") String biddingCode) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.getPolicyAndDeployByBiddingPackageCode(cid, uid, biddingCode));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    //tao to trien khai
//    @PostMapping("/create-task-force")
//    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
//    public ResponseEntity createTaskForce(@RequestHeader("cid") Long cid,
//                                                @RequestHeader("uid") String uid,
//                                                @RequestBody PolicyAndDeployCreateCommand command) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.createTaskForce(cid, uid, command));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    //tao to trien khai
//    @PostMapping("/filter-task-force")
//    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
//    public ResponseEntity filterTaskForce(@RequestHeader("cid") Long cid,
//                                          @RequestHeader("uid") String uid,
//                                          @RequestBody PolicyAndDeploySearchDto command,
//                                          Pageable pageable) {
//        try {
//            return ResponseUtils.handlerSuccess(policyAndDeployService.filterTaskForce(command, cid, pageable));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//}
//
