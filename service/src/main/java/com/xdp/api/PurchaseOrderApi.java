package com.xdp.api;

import com.xdp.dto.GetPurchaseOrderByVendorRequest;
import com.xdp.dto.PurchaseOrderDTO;
import com.xdp.dto.PurchaseOrderSearchDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.policy.utils.Permission;
import com.xdp.service.PurchaseOrderService;
import com.xdp.service.erp.PurchaseOrderErpSyncService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/purchase-order")
public class PurchaseOrderApi {
    private final PurchaseOrderService service;
    private final PurchaseOrderErpSyncService erpSyncService;

    /**
     * Đồng bộ tay PO Mua sắm đã duyệt sang PO mua hàng ERP (scm-po) — dùng khi lần tự động sau
     * duyệt bị lỗi. PO đã có mã PO mua hàng ERP thì báo lỗi, không tạo lần hai.
     */
    @PostMapping("/{id}/sync-erp")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity syncErp(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @PathVariable("id") Long id
    ) {
        try {
            return ResponseUtils.handlerSuccess(erpSyncService.syncManual(cid, uid, id));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping()
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity create(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @RequestBody PurchaseOrderDTO payload
    ) throws Exception {
        return ResponseUtils.handlerSuccess(service.create(payload, uid, cid));
    }

    @PostMapping("/check-integration")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity checkIntegration(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @RequestBody PurchaseOrderDTO payload
    ) throws Exception {
        return ResponseUtils.handlerSuccess(service.checkIntegration(cid, uid, payload));
    }

    @PostMapping("/cancel-integration/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity checkIntegration(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @PathVariable("id") Long id
    ) throws Exception {
        return ResponseUtils.handlerSuccess(service.cancelIntegration(cid, uid, id));
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getDetail(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @PathVariable("id") Long id
    ) {
        return ResponseUtils.handlerSuccess(service.getDetail(id, cid));
    }

    @GetMapping("/get-all")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getAll(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid
    ) {
        return ResponseUtils.handlerSuccess(service.getAll(cid));
    }


    @PutMapping("")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity update(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @RequestBody PurchaseOrderDTO payload
    ) throws Exception {
        return ResponseUtils.handlerSuccess(service.update( payload, uid, cid));
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity delete(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @PathVariable Long id
    ) {
        return ResponseUtils.handlerSuccess(service.delete(id));
    }


    @PostMapping("/search")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity search(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestBody PurchaseOrderSearchDto searchDto,
            Pageable pageable
    ) {
        return ResponseUtils.handlerSuccess(service.search(searchDto , cid , uid , pageable));
    }


    // Thêm vào class PurchaseOrderApi

    /**
     * API lấy thông tin Purchase Order theo vendor code
     */
    @PostMapping("/get-by-vendor")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getPurchaseOrdersByVendor(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestBody @Valid GetPurchaseOrderByVendorRequest request
    ) {
            return ResponseUtils.handlerSuccess(service.getPurchaseOrdersByVendorCode(cid, uid,
                    request.getVendorCode()));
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
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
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
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);

        }
    }

    @PostMapping("/sync-return")
    @ActionMapping(action = Permission.UPDATE)
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key"
            , schema = @Schema(implementation = String.class))
    protected ResponseEntity syncReturn(
            @Parameter(description = "Id of Company") @RequestHeader Long cid
            , @Parameter(description = "Id of User") @RequestHeader String uid
            , @RequestBody Map<String, Object> request) {
        try {
            service.syncReturn(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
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
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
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
            service.synCancel(cid, uid, request);
            return ResponseUtils.handlerSuccess();
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/document-by-purchase-order-code")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity search(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestParam("code") String code
    ) {
        return ResponseUtils.handlerSuccess(service.getAllDocumentByCode(cid , code));
    }

    /**
     * Tài liệu tham chiếu của đơn mua hàng: file đính kèm của báo giá NCC là nguồn của đơn.
     * Truyền {@code id} (PO đã lưu) hoặc {@code quotationId} (PO đang tạo mới, chưa có bản ghi,
     * FE đã prefill từ 1 báo giá cụ thể qua ?fromQuotation=) — ít nhất 1 trong 2.
     */
    /** Mã các PO còn hiệu lực đã tạo từ báo giá NCC (rỗng = chưa có, được Tạo PO). */
    @GetMapping("/by-quotation/{quotationId}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getByQuotation(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @PathVariable("quotationId") Long quotationId
    ) {
        try {
            return ResponseUtils.handlerSuccess(service.getActivePoCodesByQuotation(cid, quotationId));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/reference-document")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity referenceDocument(
            @RequestHeader("cid") Long cid,
            @RequestHeader("uid") String uid,
            @RequestParam(value = "id", required = false) Long id,
            @RequestParam(value = "quotationId", required = false) Long quotationId
    ) {
        try {
            if (id != null) {
                return ResponseUtils.handlerSuccess(service.getReferenceDocumentByPurchaseOrder(cid, id));
            }
            if (quotationId != null) {
                return ResponseUtils.handlerSuccess(service.getReferenceDocumentByQuotation(cid, quotationId));
            }
            return ResponseUtils.handlerSuccess(new java.util.ArrayList<>());
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
