package com.xdp.api;

import com.xdp.command.BpLetterCreateUpdateCommand;
import com.xdp.command.BpLetterCriteria;
import com.xdp.command.BpLetterStateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.BiddingPackageLetterService;
import com.xdp.utils.constant.EBidPermission;
import com.xdp.utils.enums.EOStateEnum;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bidding-package-letter")
public class BiddingPackageLetterApi {
    private final BiddingPackageLetterService biddingPackageLetterService;

    @GetMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestParam(value = "type", required = false) List<String> type,
                                 BpLetterCriteria bpLetterCriteria, Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageLetterService.filter(
                    companyId, userId, bpLetterCriteria,type, pageable));

        } catch (ParseException parseException) {
            return ResponseUtils.handlerException(parseException);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                  @PathVariable("id") Long id) {
        return ResponseUtils.handlerSuccess(biddingPackageLetterService.findOne(companyId, userId, id));
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @RequestBody @Valid BpLetterCreateUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageLetterService.create(companyId, userId, command));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                 @RequestBody @Valid BpLetterCreateUpdateCommand command, @PathVariable Long id){
        try {
            return ResponseUtils.handlerSuccess(biddingPackageLetterService.update(companyId, userId, command, id));
        } catch (Exception exception) {
            return ResponseUtils.handlerException(exception);
        }
    }

    @PutMapping("/{id}/change-state")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeState(@RequestHeader("cid") Long companyId, @RequestHeader("uid") String userId,
                                      @PathVariable Long id, @RequestBody BpLetterStateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(biddingPackageLetterService.changeState(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/test-ExtensionLetter/{id}")
    @ActionMapping(action = {EBidPermission.GRANT, EBidPermission.ADMIN})
    public ResponseEntity changeExtensionLetter(@RequestHeader("cid") Long companyId,
                                                @PathVariable("id") Long id,
                                                @RequestParam("state") EOStateEnum state) {

        try {
            biddingPackageLetterService.handleEOffice(companyId,id,state,null);
            return ResponseUtils.handlerSuccess("ok");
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
            biddingPackageLetterService.syncApprove(cid, uid, request);
            biddingPackageLetterService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                biddingPackageLetterService.checkLogError(request.toString() , ex.toString());
            } else {
                biddingPackageLetterService.checkLogError("not data" , "not data");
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
            biddingPackageLetterService.syncReject(cid, uid, request);
            biddingPackageLetterService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                biddingPackageLetterService.checkLogError(request.toString() , ex.toString());
            } else {
                biddingPackageLetterService.checkLogError("not data" , "not data");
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
            biddingPackageLetterService.syncWaiting(cid, uid, request);
            biddingPackageLetterService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                biddingPackageLetterService.checkLogError(request.toString() , ex.toString());
            } else {
                biddingPackageLetterService.checkLogError("not data" , "not data");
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
            biddingPackageLetterService.syncCancel(cid, uid, request);
            biddingPackageLetterService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            biddingPackageLetterService.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }
}
