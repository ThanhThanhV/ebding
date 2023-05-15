package com.xdp.api;

import com.xdp.command.EmailSendCommand;
import com.xdp.ebiddinglib.command.MailTemplateCommand;
import com.xdp.ebiddinglib.command.SendEmailCommand;
import com.xdp.ebiddinglib.services.EmailService;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.NegotiationContractReportDetail;
import com.xdp.repository.NegotiationContractReportDetailRepository;
import com.xdp.service.BiddingPackageService;
import com.xdp.service.RequestForQuotationService;
import com.xdp.utils.constant.EBidPermission;
import com.xdp.utils.enums.BiddingPackageEnum;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


@RestController
@RequiredArgsConstructor
@RequestMapping("/email")
public class EmailApi {
    private final RequestForQuotationService requestForQuotationService;
    private final BiddingPackageService biddingPackageService;
    private final EmailService _emailService;
    private final NegotiationContractReportDetailRepository negotiationContractReportDetailRepository;

    @Value("${nspace.externService.storage.previewUri:https://api.xdp.vn/xdp/storage}")
    public String storagePreviewPublicUrl;

    @PostMapping("/send")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity send(@RequestHeader("cid") Long companyId,
                               @RequestHeader("uid") String actor,
                               @RequestBody EmailSendCommand cmd) {
        if (cmd.getRfqNumber() != null) {
            requestForQuotationService.updateStateAfterSendRFQ(companyId, actor, cmd.getRfqNumber());
        }

//        update state of bidding package is invitation bidding
        if (!StringUtils.isEmpty(cmd.getBiddingPackageCode())) {
            biddingPackageService.changeState(companyId, null, cmd.getBiddingPackageCode(),
                    BiddingPackageEnum.INVITATION_BIDDING.getValue(), null);
        }
        if (cmd.getId() != null) {
            List<NegotiationContractReportDetail> list =
                    negotiationContractReportDetailRepository.findByNegotiationContractReportId(cmd.getId());

            for (NegotiationContractReportDetail item : list){
                item.setMailStatus("SENT");
            }
            negotiationContractReportDetailRepository.saveAll(list);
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

        String regex = "^[\\w!#$%&'*+/=?`{|}~^-]+(?:\\.[\\w!#$%&'*+/=?`{|}~^-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,6}";
        Pattern pattern = Pattern.compile(regex);

        List<String> userTo = new ArrayList<>();
        for (String email : cmd.getTo()) {
            String i = email;
            //Create instance of matcher
            Matcher matcher = pattern.matcher(email);
            if (matcher.matches()) {
                userTo.add(email);
            }
        }

        List<String> listBcc = new ArrayList<>(cmd.getBcc());
        listBcc.remove("null");
        List<String> listCc = new ArrayList<>(cmd.getCc());
        listCc.remove("null");
        List<String> listTo = new ArrayList<>(userTo);
        listTo.remove("null");

        //        TODO resolve send mail in separate thread
        SendEmailCommand command = SendEmailCommand.builder()
                .attachments(cmd.getAttachments())
                .bcc(new HashSet<>(listBcc))
                .cc(new HashSet<>(listCc))
                .to(new HashSet<>(listTo))
                .content(content)
                .from(cmd.getFrom())
                .fromName(cmd.getFromName())
                .subject(cmd.getSubject())
                .build();

        return ResponseUtils.handlerSuccess(_emailService.send(command));
    }

    @GetMapping("/getTemplateContent")
    @ActionMapping(action = {EBidPermission.VIEW, EBidPermission.ADMIN})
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
