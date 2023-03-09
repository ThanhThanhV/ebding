package com.xdp.api;

import com.xdp.bsrlib.command.MailTemplateCommand;
import com.xdp.bsrlib.command.SendEmailCommand;
import com.xdp.bsrlib.services.EmailService;
import com.xdp.command.EmailSendCommand;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.service.BiddingPackageService;
import com.xdp.service.RequestForQuotationService;
import com.xdp.utils.StringFormat;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.RequestForQuotationEnum;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/email")
public class EmailApi {
    private final RequestForQuotationService requestForQuotationService;
    private final BiddingPackageService biddingPackageService;
    private final EmailService _emailService;

    @Value("${nspace.externService.storage.previewUri:https://api.xdp.vn/xdp/storage}")
    public String storagePreviewPublicUrl;

    @PostMapping("/send")
    public ResponseEntity send(@RequestHeader("cid") Long companyId,
                               @RequestHeader("uid") String actor,
                               @RequestBody EmailSendCommand cmd) {
        if (cmd.getRfqNumber() != null) {
            requestForQuotationService.updateStateAfterSendRFQ(companyId, actor, cmd.getRfqNumber());
        }

//        update state of bidding package is invitation bidding
        if(!StringUtils.isEmpty(cmd.getBiddingPackageCode())){
            biddingPackageService.changeState(companyId, null, cmd.getBiddingPackageCode(),
                    BiddingPackageEnum.INVITATION_BIDDING.getValue(), null);
        }

        // return url download/preview file
        String content = cmd.getContent();
        if (cmd.getAttachmentId() != null) {
            String fileLink = "";
            for (String i : cmd.getAttachmentId()) {
                fileLink = fileLink + String.format("%s/file/preview/%s?cid=%d", storagePreviewPublicUrl, i, companyId) + "\n";
            }
            content += "\n" + fileLink;
        }

        //        TODO resolve send mail in separate thread
        SendEmailCommand command = SendEmailCommand.builder()
                .attachments(cmd.getAttachments())
                .bcc(cmd.getBcc())
                .cc(cmd.getCc())
                .to(cmd.getTo())
                .content(content)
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
