package com.xdp.api;

import com.xdp.command.AppraisalBuyerCommand;
import com.xdp.command.AppraisalVendorCommand;
import com.xdp.command.ClarifyBiddingDocumentCreateCommand;
import com.xdp.dto.ResponseDateClarifyDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.ClarifyBiddingDocument;
import com.xdp.policy.utils.Permission;
import com.xdp.service.ClarifyBiddingDocumentService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/clarify-document")
public class ClarifyBiddingDocumentApi extends BaseApi<ClarifyBiddingDocument, String> {

    private final ClarifyBiddingDocumentService clarifyBiddingDocumentService;

    public ClarifyBiddingDocumentApi(ClarifyBiddingDocumentService service) {
        super(service);
        this.clarifyBiddingDocumentService = service;
    }

    //API filter get list
    @PostMapping("/filter/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAllBuyer(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @PathVariable("biddingCode") String biddingCode,
                                      @RequestParam(value = "type", required = false) String type,
                                      @RequestParam(value = "letter", required = false) String letter,
                                      @RequestParam(value = "contentFileId", required = false) String contentFileId,
                                      @RequestBody(required = false) AppraisalBuyerCommand command,
                                      Pageable pageable) {

        try {
            return ResponseUtils.handlerSuccess(clarifyBiddingDocumentService.getClarifyBuyer(cid, uid, type, biddingCode, command, letter, contentFileId, pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API filter get list
    @PostMapping("/filter/portal/{biddingCode}")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity getAllVendor(@RequestHeader("cid") Long cid,
                                       @RequestHeader("uid") String uid,
                                       @PathVariable("biddingCode") String biddingCode,
                                       @RequestParam(value = "type", required = false) String type,
                                       @RequestParam(value = "letter", required = false) String letter,
                                       @RequestBody(required = false) AppraisalVendorCommand command,
                                       Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(clarifyBiddingDocumentService.getClarifyVendor(cid, uid, type, biddingCode, command, letter, pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API get one
    @GetMapping("/get-by-id/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getOne(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @PathVariable("id") Long id) {

        try {
            return ResponseUtils.handlerSuccess(clarifyBiddingDocumentService.getClarifyBiddingDocumentById(cid, uid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API get list
    @PostMapping("/get-by-ids")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getIds(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody Set<Long> id) {

        try {
            return ResponseUtils.handlerSuccess(clarifyBiddingDocumentService.getClarifyBiddingDocumentByIds(cid, uid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API create
    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createAppraisalBiddingDocument(@RequestHeader("cid") Long cid,
                                                         @RequestHeader("uid") String uid,
                                                         @RequestBody @Valid ClarifyBiddingDocumentCreateCommand command) {

        try {
            return ResponseUtils.handlerSuccess(clarifyBiddingDocumentService.createClarify(cid, uid, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API update
    @PutMapping("/update/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateBuyer(@RequestHeader("cid") Long cid,
                                      @RequestHeader("uid") String uid,
                                      @PathVariable("id") Long id,
                                      @RequestBody @Valid ClarifyBiddingDocumentCreateCommand command) {

        try {
            return ResponseUtils.handlerSuccess(clarifyBiddingDocumentService.updateClarifyBuyer(cid, uid, id, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API update
    @PutMapping("/update/portal/{id}")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity updateVendor(@RequestHeader("cid") Long cid,
                                       @RequestHeader("uid") String uid,
                                       @PathVariable("id") Long id,
                                       @RequestBody @Valid ClarifyBiddingDocumentCreateCommand command) {

        try {
            return ResponseUtils.handlerSuccess(clarifyBiddingDocumentService.updateClarifyVendor(cid, uid, id, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/send")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity sendQuestionOrAnswerBuyer(@RequestHeader("cid") Long cid,
                                                    @RequestHeader("uid") String uid,
                                                    @RequestParam("type") String type,
                                                    @RequestBody Set<Long> ids) {

        try {
            return ResponseUtils.handlerSuccess(clarifyBiddingDocumentService.sendFromBuyer(cid, uid, ids, type));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/send/portal")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity sendQuestionOrAnswerVendor(@RequestHeader("cid") Long cid,
                                                     @RequestHeader("uid") String uid,
                                                     @RequestParam("type") String type,
                                                     @RequestBody Set<Long> ids) {

        try {
            return ResponseUtils.handlerSuccess(clarifyBiddingDocumentService.sendFromVendor(cid, uid, ids, type));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }


    @DeleteMapping("/delete/{id}")
    @ActionMapping(action = {EBidPermission.DELETE, EBidPermission.ADMIN})
    public ResponseEntity deleteById(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @PathVariable("id") Long id) {

        try {
            return ResponseUtils.handlerSuccess(clarifyBiddingDocumentService.deleteById(cid, uid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API change state
    @PutMapping("/change-state")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeStateBiddingDocument(@RequestHeader("cid") Long cid,
                                                     @RequestHeader("uid") String uid,
                                                     @RequestBody() Set<Long> ids,
                                                     @RequestParam() String state) {
        try {
            return ResponseUtils.handlerSuccess(clarifyBiddingDocumentService.changeState(cid, uid, ids, state));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping("/update/{id}/response-date")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateResponseDate(@RequestHeader("cid") Long cid,
                                             @RequestHeader("uid") String uid,
                                             @PathVariable("id") String id,
                                             @RequestBody() @Valid ResponseDateClarifyDto cmd) {

        try {
            return ResponseUtils.handlerSuccess(clarifyBiddingDocumentService.updateResponseDate(id, cmd));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/{id}/response-date")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getResponseDate(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @PathVariable("id") String id) {

        try {
            return ResponseUtils.handlerSuccess(clarifyBiddingDocumentService.getResponseDate(id));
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
            clarifyBiddingDocumentService.syncApprove(cid, uid, request);
            clarifyBiddingDocumentService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                clarifyBiddingDocumentService.checkLogError(request.toString() , ex.toString());
            } else {
                clarifyBiddingDocumentService.checkLogError("not data" , "not data");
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
            clarifyBiddingDocumentService.syncReject(cid, uid, request);
            clarifyBiddingDocumentService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                clarifyBiddingDocumentService.checkLogError(request.toString() , ex.toString());
            } else {
                clarifyBiddingDocumentService.checkLogError("not data" , "not data");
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
            clarifyBiddingDocumentService.syncWaiting(cid, uid, request);
            clarifyBiddingDocumentService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                clarifyBiddingDocumentService.checkLogError(request.toString() , ex.toString());
            } else {
                clarifyBiddingDocumentService.checkLogError("not data" , "not data");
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
            clarifyBiddingDocumentService.syncCancel(cid, uid, request);
            clarifyBiddingDocumentService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                clarifyBiddingDocumentService.checkLogError(request.toString() , ex.toString());
            } else {
                clarifyBiddingDocumentService.checkLogError("not data" , "not data");
            }
            return ResponseUtils.handlerException(ex);
        }
    }
}
