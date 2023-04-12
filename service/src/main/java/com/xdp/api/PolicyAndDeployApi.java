package com.xdp.api;

import com.xdp.bsr.response.BsrResponse;
import com.xdp.command.PolicyAndDeployCreateCommand;
import com.xdp.command.PolicyAndDeployUpdateCommand;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.PolicyAndDeploy;
import com.xdp.service.PolicyAndDeployService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/policy-deploy")
public class PolicyAndDeployApi extends BaseApi<PolicyAndDeploy, String> {
    private final PolicyAndDeployService policyAndDeployService;

    public PolicyAndDeployApi(PolicyAndDeployService service) {
        super(service);
        this.policyAndDeployService = service;
    }

    @GetMapping("/get-by-id/{id}")
    public ResponseEntity getPolicyAndDeployId(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @PathVariable(value = "id") String id) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.getPolicyAndDeployId(cid, uid, id));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    @PostMapping("/create")
    public ResponseEntity createPolicyAndDeploy(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @RequestBody PolicyAndDeployCreateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.createPolicyAndDeploy(cid, uid, command));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity updatePolicyAndDeploy(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable(value = "id") String id,
                                                @RequestBody PolicyAndDeployUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.updatePolicyAndDeploy(cid, uid, id, command));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    @GetMapping("/get-by-bidding/{id}")
    public ResponseEntity getPolicyAndDeploy(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @PathVariable(value = "id") String id) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.getPolicyAndDeploy(cid, uid, id));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    @PutMapping("/change-state/{id}")
    public ResponseEntity changeStatePolicyAndDeploy(@RequestHeader("cid") Long cid,
                                                     @RequestHeader("uid") String uid,
                                                     @PathVariable(value = "id") String id,
                                                     @RequestParam() String state,
                                                     @RequestBody(required = false) String cancelReason) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.changeStatePolicyAndDeploy(cid, uid, id, state, cancelReason));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    @GetMapping("/check")
    public ResponseEntity checkCreatePolicyAndDeploy(@RequestHeader("cid") Long cid,
                                                     @RequestHeader("uid") String uid,
                                                     @RequestParam() String biddingType
    ) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.checkCreatePolicyAndDeploy(cid, uid, biddingType));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    @GetMapping("/get-employee")
    public ResponseEntity getEmployeeCreatePolicyAndDeploy(@RequestHeader("cid") Long cid,
                                                           @RequestHeader("uid") String uid,
                                                           @RequestParam(required = false) String teamCode,
                                                           @RequestParam() String biddingId,
                                                           @RequestParam(required = false) String biddingType
    ) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.getEmployeePolicyAndDeploy(cid, uid, biddingId, teamCode, biddingType));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }
    @GetMapping("/all-employee")
    public ResponseEntity getAllEmployeePolicyAndDeploy(@RequestHeader("cid") Long cid,
                                                           @RequestHeader("uid") String uid,
                                                           @RequestParam(required = false) String teamCode,
                                                           @RequestParam() String biddingId,
                                                           @RequestParam(required = false) String biddingType
    ) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.getEmployeePolicyAndDeploy(cid, uid, biddingId, teamCode, biddingType));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    @GetMapping("/employee/code")
    public ResponseEntity getEmployeeByCodePolicyAndDeploy(@RequestHeader("cid") Long cid,
                                                           @RequestHeader("uid") String uid,
                                                           @RequestParam(required = false) String teamCode,
                                                           @RequestParam() String biddingId
    ) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.getAllByTeamCode(cid, uid, biddingId, teamCode));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    @PostMapping("/add-adjust")
    public ResponseEntity addOrAdjustPolicyAndDeploy(@RequestHeader("cid") Long cid,
                                                     @RequestHeader("uid") String uid,
                                                     @RequestParam() String action,
                                                     @RequestBody PolicyAndDeployCreateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.addOrAdjust(cid, command.getBiddingId(), action, command));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    @PostMapping("/{id}/empty-team")
    public ResponseEntity getTeamOrAdjustPolicyAndDeploy(@RequestHeader("cid") Long cid,
                                                         @RequestHeader("uid") String uid,
                                                         @PathVariable(value = "id") String id,
                                                         @RequestBody List<String> prNumber) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.getTeamEmpty(cid, uid, id, prNumber));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

    @GetMapping("/{id}/created-team")
    public ResponseEntity getCreatedTeamOrAdjustPolicyAndDeploy(@RequestHeader("cid") Long cid,
                                                                @RequestHeader("uid") String uid,
                                                                @PathVariable(value = "id") String id) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.getTeamCreated(cid, uid, id));
        } catch (Exception ex) {
            return BsrResponse.handlerException(ex);
        }
    }

}

