package com.xdp.api;

import com.xdp.bsrlib.command.MailTemplateCommand;
import com.xdp.bsrlib.command.SendEmailCommand;
import com.xdp.bsrlib.services.EmailService;
import com.xdp.command.EmailSendCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.RequestForQuotationService;
import com.xdp.utils.enums.RequestForQuotationEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/email")
public class EmailApi {
    private final RequestForQuotationService requestForQuotationService;
    private final EmailService _emailService;

    @PostMapping("/send")
    public ResponseEntity send(@RequestHeader("cid") Long companyId,
                               @RequestHeader("uid") String actor,
                               @RequestBody EmailSendCommand cmd) {
        if (!cmd.isSendRFQAgain()) {
            requestForQuotationService.updateAfterSendMail
                    (companyId, actor, cmd.getRfqNumber(), RequestForQuotationEnum.SENT_RFQ.getValue());
        } else {
            requestForQuotationService.updateAfterSendMail
                    (companyId, actor, cmd.getRfqNumber(), RequestForQuotationEnum.REQUEST_SEND_QUOTE_AGAIN.getValue());
        }
        SendEmailCommand command = SendEmailCommand.builder()
                .attachments(cmd.getAttachments())
                .bcc(cmd.getBcc())
                .cc(cmd.getCc())
                .to(cmd.getTo())
                .content(cmd.getContent())
                .from(cmd.getFrom())
                .fromName(cmd.getFromName())
                .subject(cmd.getSubject())
                .build();

        return ResponseUtils.handlerSuccess(_emailService.send(command));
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

        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
