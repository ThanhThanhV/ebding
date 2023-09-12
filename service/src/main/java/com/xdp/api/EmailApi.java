package com.xdp.api;

import com.xdp.command.*;
import com.xdp.config.share.ConfigApi;
import com.xdp.dto.FirebaseDataNotiDTO;
import com.xdp.dto.FirebaseDto;
import com.xdp.ebiddinglib.command.MailTemplateCommand;
import com.xdp.ebiddinglib.services.EmailService;
import com.xdp.ebiddinglib.services.NotificationRestFullService;
import com.xdp.event.PushFirebaseNoticeEvent;
import com.xdp.lib.annotation.ActionMapping;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.lib.utils.ResponseUtils;
import com.xdp.model.NegotiationContractReportDetail;
import com.xdp.repository.NegotiationContractReportDetailRepository;
import com.xdp.service.*;
import com.xdp.user.share.UserService;
import com.xdp.utils.constant.Constants;
import com.xdp.utils.constant.EBidPermission;
import com.xdp.utils.enums.BiddingPackageEnum;
import com.xdp.utils.enums.BpPartStateEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.net.URL;
import java.util.*;

import static com.xdp.utils.constant.Constants.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/email")
public class EmailApi {
    private final RequestForQuotationService requestForQuotationService;
    private final BiddingPackageService biddingPackageService;
    private final EmailService _emailService;
    private final EventService eventService;
    private final NegotiationContractReportDetailRepository negotiationContractReportDetailRepository;
    private final PortalService portalService;
    private final UserService userService;
    private final BpPartService bpPartService;

    private final ConfigApi configApi;

    private final ApplicationEventPublisher applicationEventPublisher;

    @Value("${nspace.service.storage.PREVIEW_URL:https://api.xdp.vn/xdp/storage}")
    public String storagePreviewPublicUrl;

    @Value("${nspace.application:bidding-service}")
    public String applicationName;

    @PostMapping("/send-test")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity testSend(@RequestHeader("cid") Long companyId,
                                   @RequestHeader("uid") String uid,
                                   @RequestBody RawEmailSendCommand cmd) {
        try {
            // return url download/preview file
            List<String> fileLinks = new ArrayList<>();
            if (cmd.getAttachmentId() != null) {
                for (String link : cmd.getAttachmentId()) {
                    try {
                        URL url = new URL(link);
                        fileLinks.add(url.toURI().toString());
                    } catch (Exception e) {
                        fileLinks.add(String.format("%s/file/preview/%s?cid=%d", storagePreviewPublicUrl, link, companyId));
                    }
                }
            }

            Map<String, Object> mappers = MapperUtils.map(cmd.getMapper(), Map.class);

            Map<String, List<String>> to = new HashMap<>();
            to.put(EMAILS_KEY, new ArrayList<>(cmd.getTo()));
            if (cmd.getCc() != null)
                to.put(CC_EMAILS_KEY, new ArrayList<>(cmd.getCc()));
            if (cmd.getBcc() != null)
                to.put(BCC_EMAILS_KEY, new ArrayList<>(cmd.getBcc()));

            SingleEventSentByTemplateCommand mainContent = SingleEventSentByTemplateCommand.builder()
                    .userId(uid)
                    .application(applicationName)
                    .code(cmd.getCode())
                    .actions(cmd.getActions())
                    .locale("vi")
                    .channels(Set.of(Constants.EMAIL))
                    .content(cmd.getContent())
                    .title(cmd.getTitle())
                    .mappers(mappers)
                    .to(to)
                    .attachments(fileLinks)
                    .build();

            return ResponseUtils.handlerSuccess(eventService.sendByTemplates(companyId, uid, mainContent));

        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/send")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity send(@RequestHeader("cid") Long companyId,
                               @RequestHeader("uid") String uid,
                               @RequestBody EmailSendCommand cmd) {
        if (cmd.getRfqNumber() != null) {
            requestForQuotationService.updateStateAfterSendRFQ(companyId, uid, cmd.getRfqNumber());
        }

//        update state of bidding package is invitation bidding
        if (!StringUtils.isEmpty(cmd.getBiddingPackageCode())) {
            biddingPackageService.changeState(companyId, null, cmd.getBiddingPackageCode(),
                    BiddingPackageEnum.INVITATION_BIDDING.getValue(), null);
        }
        if (cmd.getId() != null) {
            List<NegotiationContractReportDetail> list =
                    negotiationContractReportDetailRepository.findByNegotiationContractReportId(cmd.getId());
            Set<String> partCode = new HashSet<>();
            String biddingCode = "";
            for (NegotiationContractReportDetail item : list) {
                item.setMailStatus("SENT");
                partCode.add(item.getPartCode());
                biddingCode = item.getBiddingCode();
            }
            if (list.size() > 0) {
                List<BpPartCreateUpdateCommand> commands = new ArrayList<>();
                for (String part : partCode) {
                    BpPartCreateUpdateCommand bpPartCreateUpdateCommand = BpPartCreateUpdateCommand.builder()
                            .state(BpPartStateEnum.INVITE_NEGOTIATE.name())
                            .partCode(part)
                            .build();
                    commands.add(bpPartCreateUpdateCommand);
                }
                bpPartService.changeState(companyId, biddingCode, commands);
            }
            negotiationContractReportDetailRepository.saveAll(list);

        }

        // return url download/preview file
        List<String> fileLinks = new ArrayList<>();
        if (cmd.getAttachmentId() != null) {
            for (String link : cmd.getAttachmentId()) {
                try {
                    URL url = new URL(link);
                    fileLinks.add(url.toURI().toString());
                } catch (Exception e) {
                    fileLinks.add(String.format("%s/file/preview/%s?cid=%d", storagePreviewPublicUrl, link, companyId));
                }
            }
        }

        Map<String, Object> mappers = new HashMap<>();
//        mappers.put("biddingId", vendor.getBiddingPackageCode());

        Map<String, List<String>> to = new HashMap<>();
        to.put(EMAILS_KEY, new ArrayList<>(cmd.getTo()));
        if (cmd.getCc() != null)
            to.put(CC_EMAILS_KEY, new ArrayList<>(cmd.getCc()));
        if (cmd.getBcc() != null)
            to.put(BCC_EMAILS_KEY, new ArrayList<>(cmd.getBcc()));

        SingleEventSentByTemplateCommand mainContent = SingleEventSentByTemplateCommand.builder()
                .userId(uid)
                .application(applicationName)
                .code(null)
                .actions(null)
                .locale("vi")
                .channels(Set.of(Constants.EMAIL))
                .content(cmd.getContent())
                .title(cmd.getSubject())
                .mappers(mappers)
                .to(to)
                .attachments(fileLinks)
                .build();

        return ResponseUtils.handlerSuccess(eventService.sendByTemplates(companyId, uid, mainContent));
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

    @PostMapping("/send-question-answer")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity sendQuestionAndAnswer(@RequestHeader("cid") Long cid,
                                                @RequestHeader("uid") String uid,
                                                @RequestParam("code") String code,
                                                @RequestParam("action") Set<String> actions,
                                                @RequestBody EmailSendCommand cmd) {
        try {
            Long companyId = portalService.getCacheCompanyByCompanyId(cid);

            Map<String, Object> mappers = new HashMap<>();
            mappers.put("biddingPackageCode", cmd.getBiddingPackageCode());
            mappers.put("representative", cmd.getRepresentative());

            Map<String, List<String>> to = new HashMap<>();
            to.put(EMAILS_KEY, new ArrayList<>(cmd.getTo()));

            SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                    .userId(uid)
                    .application(applicationName)
                    .code(code)
                    .locale("vi")
                    .actions(actions)
                    .channels(Set.of(Constants.EMAIL))
                    .mappers(mappers)
                    .to(to)
                    .build();

            return ResponseUtils.handlerSuccess(eventService.sendByTemplates(companyId, uid, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/send-buyer")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity sendBuyer(@RequestHeader("cid") Long cid,
                                    @RequestHeader("uid") String uid,
                                    @RequestParam("code") String code,
                                    @RequestParam("action") Set<String> actions,
                                    @RequestBody EmailSendCommand cmd) {
        try {
            Long companyId = portalService.getCacheCompanyByCompanyId(cid);

            Map<String, Object> mappers = new HashMap<>();
            mappers.put("biddingPackageCode", cmd.getBiddingPackageCode());
            mappers.put("representative", cmd.getRepresentative());
            mappers.put("shortName", cmd.getShortName());
            mappers.put("buyer", cmd.getBuyerFullName());

            Map<String, List<String>> to = new HashMap<>();
            to.put(EMAILS_KEY, new ArrayList<>(cmd.getTo()));

            SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                    .userId(uid)
                    .application(applicationName)
                    .code(code)
                    .locale("vi")
                    .actions(actions)
                    .channels(Set.of(Constants.EMAIL))
                    .mappers(mappers)
                    .to(to)
                    .build();

            return ResponseUtils.handlerSuccess(eventService.sendByTemplates(companyId, uid, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/test")
    protected ResponseEntity testFirebaseNoti(
            @RequestHeader("uid") String uid,
            @RequestHeader("cid") Long cid,
            @RequestBody FirebaseDataNotiDTO dataNoti) {
        try {
            var userDetail = userService.getUserInfo(cid, List.of(uid));
            if (userDetail.isEmpty()) {
                throw new BusinessException("User not found");
            }

//            if (userDetail.get(uid).get("locale") == null){
//                throw  new BusinessException("Locale not found");
//            }

            var locale = (userDetail.get(uid).get("locale") == null ? "vi" : userDetail.get(uid).get("locale")).toString();

            var mobileNotice = configApi.getTemplate(dataNoti.getCode(), cid, dataNoti.getAction(), dataNoti.getApplication());

            if (mobileNotice.isEmpty()) {
                throw new BusinessException("Notice not found");
            }

            if (mobileNotice.get(locale + ".firebase") == null) {
                throw new BusinessException("Template not found");
            }


            Set<String> toUserIds = new HashSet<String>();

            toUserIds.add(uid);
            Map<String, Object> map = new HashMap<>();
            map.put("vendorName", "Tung test");
            map.put("biddingPackageCode", "123123");
            map.put("biddingPackageName", "gói thầu test");

//            eventService.prepareNotice(cid, uid, dataNoti, map);
            FirebaseDto dto = new FirebaseDto();
            dto.setCid(cid);
            dto.setUid(uid);
            dto.setDataNoti(dataNoti);
            dto.setMap(map);
            applicationEventPublisher.publishEvent(new PushFirebaseNoticeEvent(cid, dto));
//            notificationRestFullService.publishNotice(uid, cid, "firebase", content, toUserIds);

            return ResponseUtils.handlerSuccess("ok");
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/send-confirm-referral-buyer")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity sendPowerOfAttorneyBuyer(@RequestHeader("cid") Long cid,
                                                   @RequestHeader("uid") String uid,
                                                   @RequestParam("code") String code,
                                                   @RequestParam("action") Set<String> actions,
                                                   @RequestBody EmailSendCommand cmd) {
        try {
            Long companyId = portalService.getCacheCompanyByCompanyId(cid);

            Map<String, Object> mappers = new HashMap<>();
            mappers.put("biddingPackageCode", cmd.getBiddingPackageCode());
            mappers.put("buyer", cmd.getBuyerFullName());
            mappers.put("formalName", cmd.getFormalName());

            Map<String, List<String>> to = new HashMap<>();
            to.put(EMAILS_KEY, new ArrayList<>(cmd.getTo()));

            SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                    .userId(uid)
                    .application(applicationName)
                    .code(code)
                    .locale("vi")
                    .actions(actions)
                    .channels(Set.of(Constants.EMAIL))
                    .mappers(mappers)
                    .to(to)
                    .build();

            return ResponseUtils.handlerSuccess(eventService.sendByTemplates(companyId, uid, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/send-confirm-referral")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity sendPowerOfAttorney(@RequestHeader("cid") Long cid,
                                              @RequestHeader("uid") String uid,
                                              @RequestParam("code") String code,
                                              @RequestParam("action") Set<String> actions,
                                              @RequestBody EmailSendCommand cmd) {
        try {
            Long companyId = portalService.getCacheCompanyByCompanyId(cid);

            Map<String, Object> mappers = new HashMap<>();
            mappers.put("biddingPackageCode", cmd.getBiddingPackageCode());
            mappers.put("representative", cmd.getRepresentative());
            mappers.put("formalName", cmd.getFormalName());


            Map<String, List<String>> to = new HashMap<>();
            to.put(EMAILS_KEY, new ArrayList<>(cmd.getTo()));

            SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                    .userId(uid)
                    .application(applicationName)
                    .code(code)
                    .locale("vi")
                    .actions(actions)
                    .channels(Set.of(Constants.EMAIL))
                    .mappers(mappers)
                    .to(to)
                    .build();

            return ResponseUtils.handlerSuccess(eventService.sendByTemplates(companyId, uid, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/send-notice")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity testSendNotice(@RequestHeader("cid") Long companyId,
                                         @RequestHeader("uid") String uid,
                                         @RequestBody NoticeSendCommand cmd) {

        Map<String, Object> mappers = MapperUtils.map(cmd.getMapper(), Map.class);

        Map<String, List<String>> to = new HashMap<>();
        to.put(TO, new ArrayList<>(cmd.getTo()));

        SingleEventSentByTemplateCommand mainContent = SingleEventSentByTemplateCommand.builder()
                .userId(uid)
                .application(applicationName)
                .code(cmd.getCode())
                .actions(cmd.getActions())
                .locale("vi")
                .channels(cmd.getChannels())
                .content(cmd.getContent())
                .title(cmd.getTitle())
                .mappers(mappers)
                .to(to)
//                    .attachments(fileLinks)
                .build();

        return ResponseUtils.handlerSuccess(eventService.sendByTemplates(companyId, uid, mainContent));
    }

    @PostMapping("/send-question")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity sendQuestion(@RequestHeader("cid") Long cid,
                                       @RequestHeader("uid") String uid,
                                       @RequestParam("code") String code,
                                       @RequestParam("action") Set<String> actions,
                                       @RequestBody EmailSendCommand cmd) {
        try {

            Map<String, Object> mappers = new HashMap<>();
            mappers.put("biddingPackageCode", cmd.getBiddingPackageCode());
            mappers.put("representative", cmd.getRepresentative());
            mappers.put("shortName", cmd.getShortName());


            Map<String, List<String>> to = new HashMap<>();
            to.put(EMAILS_KEY, new ArrayList<>(cmd.getTo()));

            SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                    .userId(uid)
                    .application(applicationName)
                    .code(code)
                    .locale("vi")
                    .actions(actions)
                    .channels(Set.of(Constants.EMAIL))
                    .mappers(mappers)
                    .to(to)
                    .build();

            return ResponseUtils.handlerSuccess(eventService.sendByTemplates(cid, uid, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }

    @PostMapping("/send-answer")
    @ActionMapping(action = {EBidPermission.UPDATE, EBidPermission.CREATE, EBidPermission.ADMIN})
    public ResponseEntity sendAnswer(@RequestHeader("cid") Long cid,
                                     @RequestHeader("uid") String uid,
                                     @RequestParam("code") String code,
                                     @RequestParam("action") Set<String> actions,
                                     @RequestBody EmailSendCommand cmd) {
        try {
            Long companyId = portalService.getCacheCompanyByCompanyId(cid);

            Map<String, Object> mappers = new HashMap<>();
            mappers.put("biddingPackageCode", cmd.getBiddingPackageCode());
            mappers.put("representative", cmd.getRepresentative());
            mappers.put("shortName", cmd.getShortName());
            mappers.put("buyer", cmd.getBuyerFullName());


            Map<String, List<String>> to = new HashMap<>();
            to.put(EMAILS_KEY, new ArrayList<>(cmd.getTo()));

            SingleEventSentByTemplateCommand command = SingleEventSentByTemplateCommand.builder()
                    .userId(uid)
                    .application(applicationName)
                    .code(code)
                    .locale("vi")
                    .actions(actions)
                    .channels(Set.of(Constants.EMAIL))
                    .mappers(mappers)
                    .to(to)
                    .build();

            return ResponseUtils.handlerSuccess(eventService.sendByTemplates(companyId, uid, command));
        } catch (Exception ex) {
            return ResponseUtils.handlerException(ex);
        }
    }
}
