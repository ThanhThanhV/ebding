package com.xdp.api;

import com.xdp.command.AdjustInvitationDocumentCommand;
import com.xdp.command.BiddingReportCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.AdjustInvitationDocumentService;
import com.xdp.service.BiddingReportService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.text.ParseException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/adjust-invitation-document")
public class AdjustInvitationDocumentApi {
    private final AdjustInvitationDocumentService adjustInvitationDocumentService;

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.QUESTION_ANSWER, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestBody @Valid AdjustInvitationDocumentCommand command) {
        try {
            return ResponseUtils.handlerSuccess(adjustInvitationDocumentService.create(companyId, userId, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable String id,
                                 @RequestBody @Valid AdjustInvitationDocumentCommand command) {
        try {
            return ResponseUtils.handlerSuccess(adjustInvitationDocumentService.update(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity detail(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                  @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(adjustInvitationDocumentService.detail(companyId, userId, id));
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.DELETE, EBidPermission.ADMIN})
    public ResponseEntity delete(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) throws Exception {
        return ResponseUtils.handlerSuccess(adjustInvitationDocumentService.delete(id, userId, companyId));
    }
}
