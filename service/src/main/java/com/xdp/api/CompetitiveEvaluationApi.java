package com.xdp.api;

import com.xdp.dto.CompetitiveEvaluationDto;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.CompetitiveEvaluationService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/competitive-evaluation")
public class CompetitiveEvaluationApi {

    private final CompetitiveEvaluationService service;

    @GetMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestParam(required = false) String query,
                                 @RequestParam(required = false) String biddingPackageCode,
                                 @RequestParam(required = false) String fromDate,
                                 @RequestParam(required = false) String toDate,
                                 Pageable pageable) {
        return ResponseUtils.handlerSuccess(service.filter(cid, query, biddingPackageCode, fromDate, toDate, pageable));
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity findOne(@RequestHeader("cid") Long cid,
                                  @RequestHeader("uid") String uid,
                                  @PathVariable Long id) {
        return ResponseUtils.handlerSuccess(service.findOne(cid, id));
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long cid,
                                 @RequestHeader("uid") String uid,
                                 @RequestBody CompetitiveEvaluationDto dto) {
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
                                 @PathVariable Long id,
                                 @RequestBody CompetitiveEvaluationDto dto) {
        try {
            return ResponseUtils.handlerSuccess(service.update(cid, uid, id, dto));
        } catch (Exception e) {
            return ResponseUtils.handlerException(e);
        }
    }

    @PostMapping("/sync-approve")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncApprove(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                      @RequestBody Map<String, Object> request) {
        try { service.syncApprove(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return ResponseUtils.handlerException(e); }
    }

    @PostMapping("/sync-reject")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncReject(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                     @RequestBody Map<String, Object> request) {
        try { service.syncReject(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return ResponseUtils.handlerException(e); }
    }

    @PostMapping("/sync-awaiting")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncAwaiting(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                       @RequestBody Map<String, Object> request) {
        try { service.syncWaiting(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return ResponseUtils.handlerException(e); }
    }

    @PostMapping("/sync-cancel")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncCancel(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                     @RequestBody Map<String, Object> request) {
        try { service.syncCancel(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return ResponseUtils.handlerException(e); }
    }

    @PostMapping("/get-form-data-comparison")
    @ActionMapping(action = EBidPermission.VIEW)
    public ResponseEntity getFormDataComparison(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @RequestBody Map<String, Object> payload) {
        try {
            Long rootId = payload.get("rootId") != null ? Long.valueOf(payload.get("rootId").toString()) : 0L;
            Long processInstanceId = payload.get("processInstanceId") != null ? Long.valueOf(payload.get("processInstanceId").toString()) : 0L;
            return ResponseUtils.handlerSuccess(service.getFormDataComparison(cid, rootId, processInstanceId));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/get-form-data-report")
    @ActionMapping(action = EBidPermission.VIEW)
    public ResponseEntity getFormDataReport(@RequestHeader("cid") Long cid,
                                            @RequestHeader("uid") String uid,
                                            @RequestBody Map<String, Object> payload) {
        try {
            Long rootId = payload.get("rootId") != null ? Long.valueOf(payload.get("rootId").toString()) : 0L;
            Long processInstanceId = payload.get("processInstanceId") != null ? Long.valueOf(payload.get("processInstanceId").toString()) : 0L;
            return ResponseUtils.handlerSuccess(service.getFormDataReport(cid, rootId, processInstanceId));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
