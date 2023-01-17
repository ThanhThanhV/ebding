package com.xdp.service;

import com.xdp.bsrlib.command.EventCommand;
import com.xdp.bsrlib.services.NotificationService;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@Log4j2
public class EventService implements Loggable {
    private NotificationService notificationService;

    public EventService(NotificationService _notificationService) {
        this.notificationService = _notificationService;
    }

    public Boolean sendTest(Long companyId, String uid) {
        String subject = "subject_test";
        String content = "subject_test";
        Map<String, Object> mapper = new HashMap<>();

        Set<String> toUserIds = new HashSet<>();
        toUserIds.add("a6eba2c4-0dd0-40a7-a7c2-80030d92ff2a");
        // toUserIds.add("8ebb254c-90a9-4b8d-a45b-bef107e7cc57");

        //        if (payload.getChannel().equals(Constants.NoticeType.email.name())
        //                || payload.getChannel().equals(Constants.NoticeType.web.name())) {
        //            payload.setContent(new String(Base64.getEncoder().encode(payload.getContent().getBytes(StandardCharsets.UTF_8))));
        //        }

        EventRequest event = notificationService.createNotice(companyId, "email", subject, content, toUserIds, mapper);

        notificationService.sendNotice(event);

        return Boolean.TRUE;
    }
}
