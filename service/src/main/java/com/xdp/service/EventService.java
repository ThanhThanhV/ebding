package com.xdp.service;

import com.xdp.command.*;
import com.xdp.ebiddinglib.command.SendEmailCommand;
import com.xdp.ebiddinglib.services.EmailService;
import com.xdp.ebiddinglib.services.NotificationService;
import com.xdp.dto.NoticeConfigTemplateDto;
import com.xdp.event.AddMapperToTemplateEvent;
import com.xdp.event.AsyncGrantBidsEvent;
import com.xdp.extern.NoticeConfigService;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.utils.enums.SmbActionEnum;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import com.xdp.utils.constant.Constants;

import javax.annotation.PostConstruct;
import java.util.*;

@Service
@Log4j2
public class EventService implements Loggable {
    @Value("${nspace.receiveMails:{}}")
    public String receiveMails;
    @Value("${nspace.service.event.headers}")
    public String eventHeader;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final NoticeConfigService noticeConfigService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private List<String> monitorEmails = new ArrayList<>();
    private String eventSupperUserId = null;

    @PostConstruct
    public void init() {
        JsonObject receiveMails = new JsonObject(this.receiveMails);
        if (receiveMails.containsKey("monitor")) {
            monitorEmails = Arrays.asList(receiveMails.getString("monitor").split(","));
        }

        JsonObject headers = new JsonObject(this.eventHeader);
        eventSupperUserId = headers.getString("uid");
    }

    public EventService(NotificationService _notificationService, EmailService emailService, NoticeConfigService noticeConfigService, ApplicationEventPublisher applicationEventPublisher) {
        this.notificationService = _notificationService;
        this.emailService = emailService;
        this.noticeConfigService = noticeConfigService;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public Boolean sendTest(Long companyId, String uid, EventTestCommand command) {
        String subject = "subject_test";
        String content = command.getContent();
        String channel = command.getChanel();
        Map<String, Object> mapper = new HashMap<>();

        Set<String> toUserIds = new HashSet<>(command.getUsers());

        EventRequest event = notificationService.createNotice(companyId, channel, subject, content, toUserIds, mapper);

        notificationService.sendNotice(event);

        return Boolean.TRUE;
    }

    public List<NoticeConfigTemplateDto> getTemplates(String userId, long companyId, String application, String channel, String code, String locale) {
        return noticeConfigService.getTemplates(userId, companyId, application, channel, code, locale);
    }


    public Boolean send(Long companyId, String uid, SingleEventSentCommand command) {
        command.getChannels().forEach(channel -> {
            Map<String, List<String>> to = new HashMap<>();  // command.getTo()

            Constants.EMAIL_KEY_LIST.forEach(key -> {
                List<String> contents = new ArrayList<>();
                if (command.getTo().get(key) != null) {
                    contents.addAll(command.getTo().get(key));
                }
                // add email for monitoring
                if (key.equals(Constants.BCC_EMAILS_KEY)) {
                    contents.addAll(monitorEmails);
                }

                to.put(key, contents);
            });

            // get name of package if it has not yet
            if (command.getMappers().containsKey("biddingPackageCode") && !command.getMappers().containsKey("biddingPackageName")) {
                String biddingPackageName = StaticContextAccessor.getBean(BiddingPackageService.class)
                        .getBiddingPackageNameByCode(companyId, (String) command.getMappers().get("biddingPackageCode"));
                command.getMappers().put("biddingPackageName", biddingPackageName);
            }

            EventRequest event = notificationService.createNotice(
                    companyId,
                    channel,
                    command.getTitle(),
                    command.getContent(),
                    to,
                    command.getAttachments() != null ? command.getAttachments() : new ArrayList<>(),
                    command.getMappers());
            notificationService.sendNotice(event);
        });

        return Boolean.TRUE;
    }

    /*public Boolean sendDirectEmail(Long companyId, String uid, SingleSendEmailCommand command) {
        command.getChannels().forEach(channel -> {
            List<NoticeConfigTemplateDto> noticeConfigTemplateDtos = getTemplates(uid, companyId, command.getApplication(),
                    channel, command.getCode(), command.getLocale());

            if (noticeConfigTemplateDtos.size() > 0) {
                noticeConfigTemplateDtos.forEach(tpl -> {
                    if (command.getActions() != null && !command.getActions().contains(tpl.getAction())) {
                        return;
                    }
                    SendEmailCommand sendContent = SendEmailCommand.builder()
                            .to(command.getToEmails())
                            .content(NotificationService.replace(command.getMappers(), tpl.getContent()))
                            .cc(new HashSet<>())
                            .bcc(new HashSet<>())
                            .attachments(new HashSet<>())
                            .subject(NotificationService.replace(command.getMappers(), tpl.getTitle()))
                            .build();

                    emailService.send(sendContent);
                });

            } else {
                log.error("template not found:" + command.getCode());
            }
        });
        return Boolean.TRUE;
    }*/

    public Boolean sendByTemplates(Long companyId, String userId, SingleEventSentByTemplateCommand command) {
        String uid = userId != "system" ? userId : eventSupperUserId;
        command.getChannels().forEach(channel -> {
            if (command.getContent() == null) {
                List<NoticeConfigTemplateDto> noticeConfigTemplateDtos = getTemplates(uid, companyId, command.getApplication(),
                        channel, command.getCode(), command.getLocale());

                if (noticeConfigTemplateDtos.size() > 0) {
                    noticeConfigTemplateDtos.forEach(tpl -> {
                        if (command.getActions() != null) {
                            if (tpl.getAction() == null ) return;
                            if (!command.getActions().contains(tpl.getAction())) return;
                        }
                        SingleEventSentCommand sendContent = SingleEventSentCommand.builder()
                                .content(tpl.getContent())
                                .title(tpl.getTitle())
                                .channels(Set.of(channel))
                                .mappers(command.getMappers())
                                .to(command.getTo())
                                .attachments(command.getAttachments())
                                .build();
                        send(companyId, uid, sendContent);

                        // send mapper to template
                        List<EmailConfigCreateCommand.FieldCommand> fields = new ArrayList<>();
                        if (command.getMappers() != null) {
                            command.getMappers().keySet().forEach(key -> {
                                fields.add(EmailConfigCreateCommand.FieldCommand.builder().field(key).fieldName(key).build());
                            });
                        }
                        EmailConfigCreateCommand mapperCommand = EmailConfigCreateCommand.builder()
                                .application(command.getApplication())
                                .tempCode(command.getCode())
                                .tempAction(tpl.getAction())
                                .fields(fields)
                                .build();

                        applicationEventPublisher.publishEvent(new AddMapperToTemplateEvent(this, companyId, 0, null, mapperCommand));
                    });

                } else {
                    log.error("template not found:" + command.getCode());
                }

            }
            else { // send by content
                SingleEventSentCommand sendContent = SingleEventSentCommand.builder()
                        .content(command.getContent())
                        .title(command.getTitle())
                        .channels(Set.of(channel))
                        .mappers(command.getMappers())
                        .to(command.getTo())
                        .attachments(command.getAttachments())
                        .build();
                send(companyId, uid, sendContent);
            }
        });

        return Boolean.TRUE;
    }

    //
}
