package com.xdp.api;

import com.xdp.bsrlib.command.MailTemplateCommand;
import com.xdp.bsrlib.dto.MailTemplateDto;
import com.xdp.lib.utils.ResponseUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.xdp.bsrlib.services.EmailService;
import com.xdp.bsrlib.command.SendEmailCommand;


@RestController
@RequiredArgsConstructor
@RequestMapping("/email")
public class EmailApi {

    private final EmailService _emailService;

    @PostMapping("/send")
    public ResponseEntity send(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                               @RequestBody SendEmailCommand cmd) {
        return ResponseUtils.handlerSuccess(_emailService.send(cmd));
    }

    @GetMapping("/getTemplateContent")
    public ResponseEntity getTemplateContent(@RequestHeader("cid") Long cid,
                                               @RequestHeader("uid") String uid,
                                                @RequestParam(value = "code") String code,
                                                @RequestParam(value = "action") String action,
                                                @RequestParam(value = "application") String application,
                                                @RequestParam(value = "channel") String channel) {
        try {
            MailTemplateCommand cmd = new MailTemplateCommand();
            cmd.setUserId(uid);
            cmd.setCompanyId(cid);
            cmd.setCode(code);
            cmd.setAction(action);
            cmd.setApplication(application);
            cmd.setChannel(channel);
            return ResponseUtils.handlerSuccess(_emailService.getMailContentByTemplate(cmd));

        }catch (Exception ex){
            return ResponseUtils.handlerException(ex);
        }
    }
}
