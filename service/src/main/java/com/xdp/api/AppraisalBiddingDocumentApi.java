package com.xdp.api;

import com.xdp.command.AppraisalBiddingDocumentCreateCommand;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.AppraisalBiddingDocument;
import com.xdp.policy.utils.Permission;
import com.xdp.service.AppraisalBiddingDocumentService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.Map;

@RestController
@RequestMapping("/appraisal-bidding-document")
public class AppraisalBiddingDocumentApi extends BaseApi<AppraisalBiddingDocument, String> {

    private final AppraisalBiddingDocumentService appraisalBiddingDocumentService;

    public AppraisalBiddingDocumentApi(AppraisalBiddingDocumentService service) {
        super(service);
        this.appraisalBiddingDocumentService = service;
    }

    //API filter get list
    @GetMapping("/get-all/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAllAppraisalBiddingDocument(@RequestHeader("cid") Long cid,
                                                         @RequestHeader("uid") String uid,
                                                         @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(appraisalBiddingDocumentService.getAllAppraisalBiddingDocument(id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API get one
    @GetMapping("/get-by-id/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getOneAppraisalBiddingDocument(@RequestHeader("cid") Long cid,
                                                         @RequestHeader("uid") String uid,
                                                         @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(appraisalBiddingDocumentService.getOneAppraisalBiddingDocument(id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API create
    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity createAppraisalBiddingDocument(@RequestHeader("cid") Long cid,
                                                         @RequestHeader("uid") String uid,
                                                         @RequestBody @Valid AppraisalBiddingDocumentCreateCommand command) {

        try {
            return ResponseUtils.handlerSuccess(appraisalBiddingDocumentService.createAppraisalBiddingDocument(cid, uid, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API update
    @PutMapping("/update/{id}")
    public ResponseEntity updateAppraisalBiddingDocument(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable("id") String id,
                                                @RequestBody @Valid AppraisalBiddingDocumentCreateCommand command) {

        try {
            return ResponseUtils.handlerSuccess(appraisalBiddingDocumentService.updateAppraisalBiddingDocument(cid, uid, id, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API change state
    @PutMapping("/change-state/{id}")
    public ResponseEntity changeStateBiddingDocument(@RequestHeader("cid") Long cid,
                                                     @RequestHeader("uid") String uid,
                                                     @PathVariable(value = "id") String id,
                                                     @RequestParam() String state) {
        try {
            return ResponseUtils.handlerSuccess(appraisalBiddingDocumentService.changeState(cid, uid, id, state));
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
            appraisalBiddingDocumentService.syncApprove(cid, uid, request);
            appraisalBiddingDocumentService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                appraisalBiddingDocumentService.checkLogError(request.toString() , ex.toString());
            } else {
                appraisalBiddingDocumentService.checkLogError("not data" , "not data");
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
            appraisalBiddingDocumentService.syncReject(cid, uid, request);
            appraisalBiddingDocumentService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                appraisalBiddingDocumentService.checkLogError(request.toString() , ex.toString());
            } else {
                appraisalBiddingDocumentService.checkLogError("not data" , "not data");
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
            appraisalBiddingDocumentService.syncWaiting(cid, uid, request);
            appraisalBiddingDocumentService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                appraisalBiddingDocumentService.checkLogError(request.toString() , ex.toString());
            } else {
                appraisalBiddingDocumentService.checkLogError("not data" , "not data");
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
            appraisalBiddingDocumentService.syncCancel(cid, uid, request);
            appraisalBiddingDocumentService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            appraisalBiddingDocumentService.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }
}
