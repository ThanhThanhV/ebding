//package com.xdp.api;
//
//import com.xdp.ebidding.response.EbiddingResponse;
//import com.xdp.command.BiddingDocumentCreateCommand;
//import com.xdp.command.BiddingDocumentUpdateCommand;
//import com.xdp.dto.FilterBiddingDocumentDto;
//import com.xdp.lib.annotation.ActionMapping;
//import com.xdp.lib.api.BaseApi;
//import com.xdp.lib.utils.ResponseUtils;
//import com.xdp.model.BiddingDocument;
//import com.xdp.model.PolicyAndDeploy;
//import com.xdp.policy.utils.Permission;
//import com.xdp.service.BiddingDocumentService;
//import com.xdp.utils.constant.EBidPermission;
//import io.swagger.v3.oas.annotations.Parameter;
//import io.swagger.v3.oas.annotations.enums.ParameterIn;
//import io.swagger.v3.oas.annotations.media.Schema;
//import org.springframework.data.domain.Pageable;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import jakarta.validation.Valid;
//
//import java.util.Map;
//
//@RestController
//@RequestMapping("/bidding-document-old")
//public class BiddingDocumentApi extends BaseApi<BiddingDocument, String> {
//
//    private final BiddingDocumentService biddingDocumentService;
//
//    public BiddingDocumentApi(BiddingDocumentService service) {
//        super(service);
//        this.biddingDocumentService = service;
//    }
//
//    //API filter get list
//    @PostMapping("/filter")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity filterBiddingDocument(@RequestHeader("cid") Long cid,
//                                                @RequestHeader("uid") String uid,
//                                                @RequestBody FilterBiddingDocumentDto filter,
//                                                @RequestParam String letter,
//                                                Pageable pageable) {
//
//        try {
//            return ResponseUtils.handlerSuccess(biddingDocumentService.filterBiddingDocument(cid, uid, filter, letter, pageable));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    //API get one
//    @PostMapping("/get-by-id/{id}")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity getOneBiddingDocument(@RequestHeader("cid") Long cid,
//                                                @RequestHeader("uid") String uid,
//                                                @PathVariable("id") Long id) {
//
//        try {
//            return ResponseUtils.handlerSuccess(biddingDocumentService.getOneBiddingDocument(cid, uid, id));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    @GetMapping("/get-by-code/{biddingCode}")
//    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
//    public ResponseEntity getOneBiddingDocumentbyBP(@RequestHeader("cid") Long cid,
//                                                @RequestHeader("uid") String uid,
//                                                @PathVariable("biddingCode") String biddingCode) {
//
//        try {
//            return ResponseUtils.handlerSuccess(biddingDocumentService.getOneBiddingDocumentByBiddingCode(cid, uid, biddingCode));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    //API create
//    @PostMapping("/create")
//    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
//    public ResponseEntity createBiddingDocument(@RequestHeader("cid") Long cid,
//                                                @RequestHeader("uid") String uid,
//                                                @RequestBody @Valid BiddingDocumentCreateCommand command) {
//
//        try {
//            return ResponseUtils.handlerSuccess(biddingDocumentService.createBiddingDocument(cid, uid, command));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//
//    //API update
//    @PostMapping("/update/{id}")
//    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
//    public ResponseEntity updateBiddingDocument(@RequestHeader("cid") Long cid,
//                                                @RequestHeader("uid") String uid,
//                                                @PathVariable("id") Long id,
//                                                @RequestBody @Valid BiddingDocumentUpdateCommand command) {
//
//        try {
//            return ResponseUtils.handlerSuccess(biddingDocumentService.updateBiddingDocument(cid, uid, id, command));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
//    //API change state
//    @PutMapping("/change-state/{id}")
//    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
//    public ResponseEntity changeStateBiddingDocument(@RequestHeader("cid") Long cid,
//                                                     @RequestHeader("uid") String uid,
//                                                     @PathVariable(value = "id") Long id,
//                                                     @RequestParam() String state) {
//        try {
//            return ResponseUtils.handlerSuccess(biddingDocumentService.changeStateBiddingDocument(cid, uid, id, state));
//        } catch (Exception ex) {
//            return EbiddingResponse.handlerException(ex);
//        }
//    }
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
//            biddingDocumentService.syncApprove(cid, uid, request);
//            biddingDocumentService.checkLogError(request.toString() , "success");
//            return ResponseUtils.handlerSuccess();
//        } catch (Exception ex) {
//            if(request.get("data") != null){
//                biddingDocumentService.checkLogError(request.toString() , ex.toString());
//            } else {
//                biddingDocumentService.checkLogError("not data" , "not data");
//            }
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
//            biddingDocumentService.syncReject(cid, uid, request);
//            biddingDocumentService.checkLogError(request.toString() , "success");
//            return ResponseUtils.handlerSuccess();
//        } catch (Exception ex) {
//            if(request.get("data") != null){
//                biddingDocumentService.checkLogError(request.toString() , ex.toString());
//            } else {
//                biddingDocumentService.checkLogError("not data" , "not data");
//            }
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
//            biddingDocumentService.syncWaiting(cid, uid, request);
//            biddingDocumentService.checkLogError(request.toString() , "success");
//            return ResponseUtils.handlerSuccess();
//        } catch (Exception ex) {
//            if(request.get("data") != null){
//                biddingDocumentService.checkLogError(request.toString() , ex.toString());
//            } else {
//                biddingDocumentService.checkLogError("not data" , "not data");
//            }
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
//            biddingDocumentService.syncCancel(cid, uid, request);
//            biddingDocumentService.checkLogError(request.toString() , "success");
//            return ResponseUtils.handlerSuccess();
//        } catch (Exception ex) {
//            biddingDocumentService.checkLogError(request.toString() , ex.toString());
//            return ResponseUtils.handlerException(ex);
//        }
//    }
//}
