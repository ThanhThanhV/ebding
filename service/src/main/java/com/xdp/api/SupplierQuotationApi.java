package com.xdp.api;

import com.xdp.dto.SupplierQuotationDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.SupplierQuotationService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/supplier-quotation")
public class SupplierQuotationApi {

    private final SupplierQuotationService service;

    @GetMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestParam(value = "query", required = false) String query,
                                 @RequestParam(value = "state", required = false) List<String> states,
                                 @RequestParam(value = "vendorCode", required = false) String vendorCode,
                                 @RequestParam(value = "createdBys", required = false) List<String> createdBys,
                                 @RequestParam(value = "fromDate", required = false) String fromDate,
                                 @RequestParam(value = "toDate", required = false) String toDate,
                                 @RequestParam(value = "shoppingSectorIds", required = false) List<Long> shoppingSectorIds,
                                 Pageable pageable) throws ParseException {
        return ResponseUtils.handlerSuccess(service.filter(cid, query, states, vendorCode, createdBys, fromDate, toDate, shoppingSectorIds, pageable));
    }

    /** Báo giá đã phê duyệt của gói (mỗi NCC phiên bản mới nhất, kèm hàng hoá) — Hồ sơ chào giá chỉ định. */
    @GetMapping("/approved-by-package/{biddingPackageCode}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity approvedByPackage(@RequestHeader("cid") Long cid,
                                            @RequestHeader("uid") String uid,
                                            @PathVariable("biddingPackageCode") String biddingPackageCode) {
        return ResponseUtils.handlerSuccess(service.findApprovedByPackage(cid, biddingPackageCode));
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long cid,
                                  @RequestHeader("uid") String uid,
                                  @PathVariable("id") Long id) {
        return ResponseUtils.handlerSuccess(service.findOne(cid, id));
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody SupplierQuotationDto dto) {
        try {
            return ResponseUtils.handlerSuccess(service.create(cid, uid, dto));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @PathVariable("id") Long id,
                                 @RequestBody SupplierQuotationDto dto) {
        try {
            return ResponseUtils.handlerSuccess(service.update(cid, uid, id, dto));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PostMapping("/sync-approve")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncApprove(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                      @RequestBody Map<String, Object> request) {
        try { service.syncApprove(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return ResponseUtils.handlerException(e); }
    }

    @PostMapping("/sync-reject")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncReject(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                     @RequestBody Map<String, Object> request) {
        try { service.syncReject(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return ResponseUtils.handlerException(e); }
    }

    @PostMapping("/sync-awaiting")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncAwaiting(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                       @RequestBody Map<String, Object> request) {
        try { service.syncWaiting(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return ResponseUtils.handlerException(e); }
    }

    @PostMapping("/sync-init")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncInit(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                   @RequestBody Map<String, Object> request) {
        try { service.syncInit(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return ResponseUtils.handlerException(e); }
    }

    @PostMapping("/sync-cancel")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, description = "Addition Key to bypass authen", name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncCancel(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                     @RequestBody Map<String, Object> request) {
        try { service.syncCancel(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return ResponseUtils.handlerException(e); }
    }
}
