package com.xdp.api;

import com.xdp.command.NoticeConfigCreateOrUpdateCommand;
import com.xdp.command.NoticeConfigItemCreateOrUpdateCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BiddingNoticeConfigService;
import com.xdp.utils.ValidList;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/notice-config")
public class NoticeConfigApi {
    private final BiddingNoticeConfigService noticeConfigService;

    public NoticeConfigApi(BiddingNoticeConfigService noticeConfigService) {
        this.noticeConfigService = noticeConfigService;
    }

    @GetMapping("")
    public ResponseEntity list(@RequestHeader("cid") Long companyId,
                               @RequestHeader("uid") String userId) {
        return ResponseUtils.handlerSuccess(noticeConfigService.filter(companyId, userId));
    }

    @GetMapping("/default")
    public ResponseEntity defaultContent(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String userId,
                                         @RequestParam(required = true) String biddingType) {
        return ResponseUtils.handlerSuccess(noticeConfigService.defaultContent(companyId, userId, biddingType));
    }

    @PostMapping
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

    @GetMapping("/{id}")
    public ResponseEntity detail(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) {
        return ResponseUtils.handlerSuccess(noticeConfigService.detail(companyId, userId, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity delete(@RequestHeader("cid") Long companyId,
                                 @RequestHeader("uid") String userId,
                                 @PathVariable("id") String id) throws Exception {
        return ResponseUtils.handlerSuccess(noticeConfigService.delete(id, userId, companyId));
    }

    @PostMapping("/{id}/items")
    public ResponseEntity createOrUpdateItems(@RequestHeader("cid") Long companyId,
                                              @RequestHeader("uid") String userId,
                                              @PathVariable("id") String configId,
                                              @RequestBody @Valid ValidList<NoticeConfigItemCreateOrUpdateCommand> command) {
        try {
            return ResponseUtils.handlerSuccess(noticeConfigService.createOrUpdateItems(companyId, userId, configId, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @GetMapping("/{id}/items")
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

