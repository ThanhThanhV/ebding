package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.command.HsCreateUpdateCommand;
import com.xdp.command.HsStateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.HandleSituationLetterService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/handle-situation-letter")
public class HandleSituationLetterApi {
    private final HandleSituationLetterService handleSituationLetterService;

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @RequestBody HsCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.create(companyId, actorId, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String actorId,
                                         @PathVariable Long id) {
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.findOne(companyId, actorId, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @PathVariable Long id,
                                 @RequestBody @Valid HsCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.update(companyId, actorId, id, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/by-bidding-package/{code}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByBiddingPackageCode(@RequestHeader("cid") Long companyId,
                                                  @RequestHeader("uid") String actorId,
                                                  @PathVariable String code,
                                                  @RequestParam(required = false, defaultValue = "PROPOSE") String cateGory,
                                                  @RequestParam(required = false, defaultValue = "RE_OFFER") String method,
                                                  @RequestParam(required = false) Boolean negotiateInvitation) {
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.getByBiddingPackageCode(
                    companyId, actorId, code, cateGory, method, negotiateInvitation));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping("/{id}/change-state")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changState(@RequestHeader("cid") Long companyId,
                                     @RequestHeader("uid") String actorId,
                                     @PathVariable Long id,
                                     @RequestBody HsStateCommand command){
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.changeState(companyId, actorId, id, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/bidding-package/{code}/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String actorId,
                                                 @PathVariable String code,
                                                 @RequestParam(required = false) String state,
                                                 @RequestParam(required = false, defaultValue = "PROPOSE") String categoryCode,
                                                 @RequestParam(required = false, defaultValue = "RE_OFFER") String method,
                                                 @RequestParam(required = false) Boolean negotiateInvitation){
        try {
            Set<String> methods = Set.of(method);
            List<String> states = state == null ? null : List.of(state);
            return ResponseUtils.handlerSuccess(handleSituationLetterService.filterByBiddingPackageV2(
                    companyId, code,  methods, categoryCode, negotiateInvitation, states));
        }
        catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/bidding-package/{code}/vendors")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterVendorsByBiddingPackage(@RequestHeader("cid") Long companyId,
                                                 @RequestHeader("uid") String actorId,
                                                 @PathVariable String code,
                                                 @RequestParam(required = false) String state,
                                                 @RequestParam(required = false, defaultValue = "PROPOSE") String categoryCode,
                                                 @RequestParam(required = false, defaultValue = "RE_OFFER") String method,
                                                 @RequestParam(required = false) Boolean negotiateInvitation,
                                                 @RequestParam(required = false) String order,
                                                 @RequestParam(required = false) String groupVersion){
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.filterVendorsByBiddingPackage
                    (companyId, code,  method, categoryCode, negotiateInvitation, state, order, groupVersion));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/bidding-package/{code}/submit-vendors")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterSubmitVendors(@RequestHeader("cid") Long companyId,
                                                @RequestHeader("uid") String actorId,
                                                @PathVariable String code){
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.filterSubmitVendors(companyId, actorId, code));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/bidding-package/{code}/re-offer-vendors")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterReOfferVendorHistory(@RequestHeader("cid") Long companyId,
                                              @RequestHeader("uid") String actorId,
                                              @PathVariable String code,
                                              @RequestParam(required = false) String groupVersion){
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.filterSubmitVendorHistory
                    (companyId, actorId, code, groupVersion));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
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
            handleSituationLetterService.syncApprove(cid, uid, request);
            handleSituationLetterService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                handleSituationLetterService.checkLogError(request.toString() , ex.toString());
            } else {
                handleSituationLetterService.checkLogError("not data" , "not data");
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
            handleSituationLetterService.syncReject(cid, uid, request);
            handleSituationLetterService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                handleSituationLetterService.checkLogError(request.toString() , ex.toString());
            } else {
                handleSituationLetterService.checkLogError("not data" , "not data");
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
            handleSituationLetterService.syncWaiting(cid, uid, request);
            handleSituationLetterService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                handleSituationLetterService.checkLogError(request.toString() , ex.toString());
            } else {
                handleSituationLetterService.checkLogError("not data" , "not data");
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
            handleSituationLetterService.syncCancel(cid, uid, request);
            handleSituationLetterService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            handleSituationLetterService.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }

    //dung cho goi mua sam
    //dung de check kiem tra xlth
    @GetMapping("/allow-create-xlth/{code}")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity allowCreateXlth(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @PathVariable String code) {
        try {
            return ResponseUtils.handlerSuccess(handleSituationLetterService.allowCreateXlth(code, cid, uid));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }


}
