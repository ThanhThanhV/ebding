package com.xdp.api;

import com.xdp.command.BiddingDecisionNoteCommand;
import com.xdp.command.BiddingDecisionNotePatchUpdateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BiddingDecisionNoteService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.text.ParseException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bidding-decision-note")
public class BiddingDecisionNoteApi {
    private final BiddingDecisionNoteService biddingDecisionNoteService;

    @GetMapping
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity filter(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 Pageable pageable) {
        try {
            return ResponseUtils.handlerSuccess(biddingDecisionNoteService.filter(companyId, userId, pageable));

        } catch (ParseException parseException) {
            return ResponseUtils.handlerException(parseException);
        }
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestBody @Valid BiddingDecisionNoteCommand command) {
        try {
            return ResponseUtils.handlerSuccess(biddingDecisionNoteService.create(companyId, userId, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable String id,
                                 @RequestBody @Valid BiddingDecisionNoteCommand command) {
        try {
            return ResponseUtils.handlerSuccess(biddingDecisionNoteService.update(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity detail(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                  @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(biddingDecisionNoteService.detail(companyId, userId, id));
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.DELETE, EBidPermission.ADMIN})
    public ResponseEntity delete(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) throws Exception {
        return ResponseUtils.handlerSuccess(biddingDecisionNoteService.delete(id, userId, companyId));
    }

    @PutMapping("/{id}/vendor-sent")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity vendorSent(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable String id,
                                 @RequestBody @Valid BiddingDecisionNotePatchUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(biddingDecisionNoteService.patchUpdate(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
