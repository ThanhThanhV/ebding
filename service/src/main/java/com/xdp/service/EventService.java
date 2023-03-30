package com.xdp.service;

import com.xdp.bsrlib.command.SendEmailCommand;
import com.xdp.bsrlib.services.EmailService;
import com.xdp.bsrlib.services.NotificationService;
import com.xdp.command.EventTestCommand;
import com.xdp.command.SingleEventSentByTemplateCommand;
import com.xdp.command.SingleEventSentCommand;
import com.xdp.command.SingleSendEmailCommand;
import com.xdp.dto.NoticeConfigTemplateDto;
import com.xdp.extern.NoticeConfigService;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.ResponseUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Log4j2
public class EventService implements Loggable {
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final NoticeConfigService noticeConfigService;

    public EventService(NotificationService _notificationService, EmailService emailService, NoticeConfigService noticeConfigService) {
        this.notificationService = _notificationService;
        this.emailService = emailService;
        this.noticeConfigService = noticeConfigService;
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
            EventRequest event = notificationService.createNotice(companyId, channel, command.getTitle(),
                    command.getContent(), command.getToUserIds(), command.getMappers());
            notificationService.sendNotice(event);
        });

        return Boolean.TRUE;
    }

    public Boolean sendDirectEmail(Long companyId, String uid, SingleSendEmailCommand command) {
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
//                            .from(cmd.getFrom())
//                            .fromName(cmd.getFromName())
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
    }

    public Boolean sendByTemplates(Long companyId, String uid, SingleEventSentByTemplateCommand command) {
        command.getChannels().forEach(channel -> {
            List<NoticeConfigTemplateDto> noticeConfigTemplateDtos = getTemplates(uid, companyId, command.getApplication(),
                    channel, command.getCode(), command.getLocale());

            if (noticeConfigTemplateDtos.size() > 0) {
                noticeConfigTemplateDtos.forEach(tpl -> {
                    if (command.getActions() != null && !command.getActions().contains(tpl.getAction())) {
                        return;
                    }
                    SingleEventSentCommand sendContent = SingleEventSentCommand.builder()
                            .content(tpl.getContent())
                            .title(tpl.getTitle())
                            .channels(Set.of(channel))
                            .mappers(command.getMappers())
                            .toUserIds(command.getToUserIds())
                            .build();
                    send(companyId, uid, sendContent);
                });

            } else {
                log.error("template not found:" + command.getCode());
            }
        });

        return Boolean.TRUE;
    }

    //
}
