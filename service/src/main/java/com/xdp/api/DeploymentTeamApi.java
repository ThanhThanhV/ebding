package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.command.DeploymentTeamAdjustCommand;
import com.xdp.command.DeploymentTeamCreateCommand;
import com.xdp.command.PolicyAndDeployCreateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.PolicyDeployAndTeam;
import com.xdp.service.DeploymentTeamService;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/team")
public class DeploymentTeamApi extends BaseApi<PolicyDeployAndTeam, String> {
    private final DeploymentTeamService policyAndDeployService;

    public DeploymentTeamApi(DeploymentTeamService service) {
        super(service);
        this.policyAndDeployService = service;
    }

    @GetMapping("/get-by-id/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getDeploymentTeam(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @PathVariable(value = "id") String id) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.getPrDeploymentTeam(cid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/get-by-pr/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByPRNumber(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @PathVariable(value = "id") String id) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.getByPrNumber(cid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/get-team/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getTeamApprovedByPRNumber(@RequestHeader("cid") Long cid,
                                        @RequestHeader("uid") String uid,
                                        @PathVariable(value = "id") String id) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.getTeamApprovedByPRNumber(cid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }


    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createDeploymentTeam(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @RequestBody DeploymentTeamCreateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.createPrDeploymentTeam(cid, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping("/update/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateDeploymentTeam(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable(value = "id") String id,
                                                @RequestBody DeploymentTeamCreateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.updatePrDeploymentTeam(cid, command, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @DeleteMapping("/delete/{id}")
    @ActionMapping(action = {EBidPermission.DELETE, EBidPermission.ADMIN})
    public ResponseEntity deleteDeploymentTeam(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @PathVariable(value = "id") String id) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.deleteById(cid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping("/change-state/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeStateDeploymentTeam(@RequestHeader("cid") Long cid,
                                                     @RequestHeader("uid") String uid,
                                                     @PathVariable(value = "id") String id,
                                                     @RequestParam() String state,
                                                     @RequestBody(required = false) String cancelReason) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.changeStatePolicyAndDeploy(cid, uid, id, state, cancelReason));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/have-expertise-estimate-team")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity checkTeam(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @RequestParam() String biddingCode,
                                          @RequestBody(required = false) Set<String> prNumbers) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.checkTeam(cid, prNumbers, biddingCode));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/list-newest-team")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getNewestTeam(@RequestHeader("cid") Long cid,
                                    @RequestHeader("uid") String uid,
                                    @RequestBody(required = false) Set<String> prNumbers) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.getNewestTeam(cid, prNumbers));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/add-adjust")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity addOrAdjustPolicyAndDeploy(@RequestHeader("cid") Long cid,
                                                     @RequestHeader("uid") String uid,
                                                     @RequestParam() String action,
                                                     @RequestBody DeploymentTeamAdjustCommand command) {
        try {
            return ResponseUtils.handlerSuccess(policyAndDeployService.addOrAdjust(cid, command.getPrNumber(),action, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

}

