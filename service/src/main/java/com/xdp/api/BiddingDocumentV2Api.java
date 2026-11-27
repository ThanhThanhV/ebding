package com.xdp.api;

import com.xdp.command.BidDocumentDto;
import com.xdp.command.BiddingDocumentCreateCommand;
import com.xdp.command.BiddingDocumentUpdateCommand;
import com.xdp.dto.EmailSendDto;
import com.xdp.dto.FilterBiddingDocumentDto;
import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.api.BaseApi;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.BiddingDocument;
import com.xdp.policy.utils.Permission;
import com.xdp.service.BiddingDocumentService;
import com.xdp.service.BiddingDocumentV2Service;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/bidding-document")
public class BiddingDocumentV2Api extends BaseApi<BiddingDocument, Long> {

    private final BiddingDocumentV2Service biddingDocumentService;

    public BiddingDocumentV2Api(BiddingDocumentV2Service service) {
        super(service);
        this.biddingDocumentService = service;
    }

    //API filter get list
    @PostMapping("/filter")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filterBiddingDocument(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @RequestBody FilterBiddingDocumentDto filter,
                                                @RequestParam String letter,
                                                Pageable pageable) {

        try {
            return ResponseUtils.handlerSuccess(biddingDocumentService.filterBiddingDocument(cid, uid, filter, letter, pageable));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/get-all")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAll(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid) {

        try {
            return ResponseUtils.handlerSuccess(biddingDocumentService.getAll(cid));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API get one
    @PostMapping("/get-by-id/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getOneBiddingDocument(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable("id") Long id) {

        try {
            return ResponseUtils.handlerSuccess(biddingDocumentService.getOneBiddingDocument(cid, uid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    /**
     * Báo giá NCC đã chỉ định ở hồ sơ chào giá đã duyệt mới nhất của gói — PO chọn gói "Mua sắm nhỏ lẻ" dùng để điền
     * NCC và hàng. data = {biddingDocumentId, biddingDocumentCode, selectedQuotationId} hoặc null nếu chưa có.
     */
    @GetMapping("/selected-quotation/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity selectedQuotation(@RequestHeader("cid") Long cid,
                                            @PathVariable("biddingCode") String biddingCode) {
        try {
            return ResponseUtils.handlerSuccess(biddingDocumentService.findSelectedQuotation(cid, biddingCode));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/get-by-code/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getOneBiddingDocumentbyBP(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable("biddingCode") String biddingCode) {

        try {
            return ResponseUtils.handlerSuccess(biddingDocumentService.getOneBiddingDocumentByBiddingCode(cid, uid, biddingCode));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API create
    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity createBiddingDocument(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @RequestBody @Valid BidDocumentDto command) {

        try {
            return ResponseUtils.handlerSuccess(biddingDocumentService.createBiddingDocument(cid, uid, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    //API update
    @PostMapping("/update/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity updateBiddingDocument(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @PathVariable("id") Long id,
                                                @RequestBody @Valid BidDocumentDto command) {

        try {
            return ResponseUtils.handlerSuccess(biddingDocumentService.updateBiddingDocument(cid, uid, id, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    /**
     * FE hỏi để ẩn/hiện nút phê duyệt — cùng điều kiện với chặn ở sync-approve.
     * Trả {"canApprove": bool, "reason": "lý do khi false", "selectedQuotationId": id|null}.
     */
    @GetMapping("/{id}/can-approve")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity checkCanApprove(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @PathVariable("id") Long id) {
        try {
            return ResponseUtils.handlerSuccess(biddingDocumentService.checkCanApprove(cid, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    /** Chỉ định NCC (báo giá đã duyệt) cho hồ sơ chào giá chỉ định đang duyệt. Body: {"quotationId": 123}. */
    @PostMapping("/{id}/select-quotation")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity selectQuotation(@RequestHeader("cid") Long cid,
                                          @RequestHeader("uid") String uid,
                                          @PathVariable("id") Long id,
                                          @RequestBody java.util.Map<String, Object> body) {
        try {
            Object q = body == null ? null : body.get("quotationId");
            Long quotationId = q == null || q.toString().isBlank() ? null : Long.valueOf(q.toString());
            return ResponseUtils.handlerSuccess(biddingDocumentService.selectQuotation(cid, uid, id, quotationId));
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
            biddingDocumentService.syncApprove(cid, uid, request);
            biddingDocumentService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                biddingDocumentService.checkLogError(request.toString() , ex.toString());
            } else {
                biddingDocumentService.checkLogError("not data" , "not data");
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
            biddingDocumentService.syncReject(cid, uid, request);
            biddingDocumentService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                biddingDocumentService.checkLogError(request.toString() , ex.toString());
            } else {
                biddingDocumentService.checkLogError("not data" , "not data");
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
            biddingDocumentService.syncWaiting(cid, uid, request);
            biddingDocumentService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            if(request.get("data") != null){
                biddingDocumentService.checkLogError(request.toString() , ex.toString());
            } else {
                biddingDocumentService.checkLogError("not data" , "not data");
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
            biddingDocumentService.syncCancel(cid, uid, request);
            biddingDocumentService.checkLogError(request.toString() , "success");
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            biddingDocumentService.checkLogError(request.toString() , ex.toString());
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/vendor-emails/{biddingCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getVendorEmails(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @PathVariable("biddingCode") String biddingCode) {
        try {
            return ResponseUtils.handlerSuccess(biddingDocumentService.getVendorEmails(cid, biddingCode));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/send-email/{id}")
    @ActionMapping(action = Permission.VIEW)
    public ResponseEntity sendEmail(
            @Parameter(description = "Id of Company") @RequestHeader Long cid,
            @Parameter(description = "Id of User") @RequestHeader String uid,
            @RequestBody EmailSendDto dto,
            @PathVariable("id") Long id) {
        try {
            return ResponseUtils.handlerSuccess(biddingDocumentService.sendEmailInvite(dto, cid, uid, id));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PostMapping("/get-form-data")
    @ActionMapping(action = EBidPermission.VIEW)
    public ResponseEntity getFormData(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestBody Map<String, Object> payload) {
        try {
            Long rootId = payload.get("rootId") != null ? Long.valueOf(payload.get("rootId").toString()) : 0L;
            Long processInstanceId = payload.get("processInstanceId") != null ? Long.valueOf(payload.get("processInstanceId").toString()) : 0L;
            return ResponseUtils.handlerSuccess(biddingDocumentService.getFormData(cid, rootId, processInstanceId));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
