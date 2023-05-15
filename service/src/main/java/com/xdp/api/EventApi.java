package com.xdp.api;

import com.xdp.command.EventTestCommand;
import com.xdp.command.SingleEventSentCommand;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.EventService;
import com.xdp.utils.constant.EBidPermission;
import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/event")
public class EventApi {
    private final EventService eventService;
    @PostMapping("/send-test")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity sendTest(@RequestHeader("cid") Long companyId,
                                   @RequestHeader("uid") String uid,
                                   @RequestBody EventTestCommand command) {
        return ResponseUtils.handlerSuccess(eventService.sendTest(companyId, uid, command));
    }

    @PostMapping("/send-email")
    @ActionMapping(action = {EBidPermission.SELF_CHECK, EBidPermission.ADMIN})
    public ResponseEntity sendEmail(@RequestHeader("cid") Long companyId,
                                   @RequestHeader("uid") String uid,
                                   @RequestBody SingleEventSentCommand command) {
        return ResponseUtils.handlerSuccess(eventService.send(companyId, uid, command));
    }
}
