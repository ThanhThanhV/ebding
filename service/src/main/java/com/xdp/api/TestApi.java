package com.xdp.api;

import com.xdp.command.EmailSendCommand;
import com.xdp.ebiddinglib.command.MailTemplateCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.MoveJoinBriefService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequiredArgsConstructor
@RequestMapping("/test")
public class TestApi {
    private final MoveJoinBriefService moveJoinBriefService;

    @PostMapping("/send")
    @ActionMapping(action = {EBidPermission.ADMIN})
    public ResponseEntity moveFileAndGrand(@RequestHeader("cid") Long cid,
                                           @RequestHeader("uid") String uid,
                                           @RequestBody HashMap<String, Object> cmd) {
        try {
//            return ResponseUtils.handlerSuccess(moveJoinBriefService.moveFileAndGrand(cid, uid, cmd));
            return ResponseUtils.handlerSuccess(Boolean.TRUE);

        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
