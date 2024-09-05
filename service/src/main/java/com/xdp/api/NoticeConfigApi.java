package com.xdp.api;

import com.xdp.command.NoticeConfigCreateOrUpdateCommand;
import com.xdp.command.NoticeConfigItemCreateOrUpdateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BiddingNoticeConfigService;
import com.xdp.utils.ValidList;
import com.xdp.utils.constant.EBidPermission;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/notice-config")
public class NoticeConfigApi {
    private final BiddingNoticeConfigService noticeConfigService;

    public NoticeConfigApi(BiddingNoticeConfigService noticeConfigService) {
        this.noticeConfigService = noticeConfigService;
    }

    @GetMapping("")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity list(@RequestHeader("cid") Long companyId,
                               @RequestHeader("uid") String userId) {
        return ResponseUtils.handlerSuccess(noticeConfigService.filter(companyId, userId));
    }

    @GetMapping("/default")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity defaultContent(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String userId,
                                         @RequestParam(required = true) String biddingType) {
        return ResponseUtils.handlerSuccess(noticeConfigService.defaultContent(companyId, userId, biddingType));
    }

    @PostMapping
    @ActionMapping(action = {EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity create(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @RequestBody @Valid NoticeConfigCreateOrUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(noticeConfigService.create(companyId, userId, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PutMapping("/{id}")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity update(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable String id,
                                 @RequestBody @Valid NoticeConfigCreateOrUpdateCommand command) {
        try {
            return ResponseUtils.handlerSuccess(noticeConfigService.update(companyId, userId, id, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/{id}/change-state")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.ADMIN})
    public ResponseEntity changeState(@RequestHeader("cid") Long companyId,
                                      @RequestHeader("uid") String userId,
                                      @PathVariable String id) {
        try {
            return ResponseUtils.handlerSuccess(noticeConfigService.changeState(companyId, userId, id));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/{id}")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity detail(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(noticeConfigService.detail(companyId, userId, id));
    }

    @DeleteMapping("/{id}")
    @ActionMapping(action = {EBidPermission.DELETE, EBidPermission.ADMIN})
    public ResponseEntity delete(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) throws Exception {
        return ResponseUtils.handlerSuccess(noticeConfigService.delete(id, userId, companyId));
    }

    @GetMapping("/{id}/items")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
    public ResponseEntity getItems(@RequestHeader("cid") Long companyId,
                                              @RequestHeader("uid") String userId,
                                              @PathVariable("id") String configId) {
        try {
            return ResponseUtils.handlerSuccess(noticeConfigService.getItems(companyId, userId, configId));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

}

