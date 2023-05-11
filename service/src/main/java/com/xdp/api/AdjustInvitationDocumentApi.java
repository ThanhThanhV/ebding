package com.xdp.api;

import com.xdp.command.AdjustInvitationDocumentCommand;
import com.xdp.command.BiddingReportCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.AdjustInvitationDocumentService;
import com.xdp.service.BiddingReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.text.ParseException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/adjust-invitation-document")
public class AdjustInvitationDocumentApi {
    private final AdjustInvitationDocumentService adjustInvitationDocumentService;

    @PostMapping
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
    public ResponseEntity detail(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                  @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(adjustInvitationDocumentService.detail(companyId, userId, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity delete(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) throws Exception {
        return ResponseUtils.handlerSuccess(adjustInvitationDocumentService.delete(id, userId, companyId));
    }
}
