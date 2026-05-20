package com.xdp.api;

import com.xdp.ebidding.response.EbiddingResponse;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.PaymentProposalModel;
import com.xdp.service.PaymentProposalService;
import com.xdp.utils.constant.EBidPermission;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payment-proposal")
public class PaymentProposalAPI {
    private final PaymentProposalService paymentProposalService;

    @PostMapping("/create")
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @RequestBody PaymentProposalModel command) {
        try {
            Instant dueDateBase = command.getDue_date_base();

            if (dueDateBase != null) {
                Instant dueDate = dueDateBase.plus(command.getTerm(), ChronoUnit.DAYS);
                command.setDue_date(dueDate);
            }

            command.setCompanyId(companyId);

            return ResponseUtils.handlerSuccess(
                    paymentProposalService.create(companyId, actorId, command)
            );
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/search")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity search(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @RequestParam(required = false) String request_code,
                                 @RequestParam(required = false) String create_dt_from,
                                 @RequestParam(required = false) String create_dt_to
    ) {
        try {
            return ResponseUtils.handlerSuccess(paymentProposalService.listCondition(companyId, request_code, create_dt_from, create_dt_to));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getById(@RequestHeader("cid") Long companyId,
                                  @RequestHeader("uid") String actorId,
                                  @PathVariable("id") Long id) {
        try {
            return ResponseUtils.handlerSuccess(paymentProposalService.getById(companyId, id));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String actorId,
                                 @PathVariable("id") Long id,
                                 @RequestBody PaymentProposalModel command) {
        try {
            return ResponseUtils.handlerSuccess(paymentProposalService.update(companyId, actorId, id, command));
        } catch (Exception ex) {
            return EbiddingResponse.handlerException(ex);
        }
    }

    @PostMapping("/sync-approve")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncApprove(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                      @RequestBody Map<String, Object> request) {
        try { paymentProposalService.syncApprove(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return EbiddingResponse.handlerException(e); }
    }

    @PostMapping("/sync-reject")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncReject(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                     @RequestBody Map<String, Object> request) {
        try { paymentProposalService.syncReject(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return EbiddingResponse.handlerException(e); }
    }

    @PostMapping("/sync-awaiting")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncAwaiting(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                       @RequestBody Map<String, Object> request) {
        try { paymentProposalService.syncWaiting(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return EbiddingResponse.handlerException(e); }
    }

    @PostMapping("/sync-init")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncInit(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                   @RequestBody Map<String, Object> request) {
        try { paymentProposalService.syncInit(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return EbiddingResponse.handlerException(e); }
    }

    @PostMapping("/sync-cancel")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    @Parameter(in = ParameterIn.HEADER, name = "key", schema = @Schema(implementation = String.class))
    public ResponseEntity syncCancel(@RequestHeader("cid") Long cid, @RequestHeader("uid") String uid,
                                     @RequestBody Map<String, Object> request) {
        try { paymentProposalService.syncCancel(cid, uid, request); return ResponseUtils.handlerSuccess(); }
        catch (Exception e) { return EbiddingResponse.handlerException(e); }
    }
}
