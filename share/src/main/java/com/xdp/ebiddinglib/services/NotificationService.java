package com.xdp.ebiddinglib.services;

import com.xdp.ebiddinglib.command.EventCommand;
import com.xdp.kafka.dto.EventRequest;
import lombok.extern.java.Log;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.util.*;
import java.util.regex.Matcher;

import static com.xdp.lib.utils.Constants.PATTERN_URI;

@Service
@Transactional
@Log
public class NotificationService {
    public static final String TO = "to";
    public static final String CC = "cc";
    public static final String BCC = "bcc";
    public static final String EMAILS_KEY="emails";
    public static final String CC_EMAILS_KEY="cc_emails";
    public static final String BCC_EMAILS_KEY="bcc_emails";

    private final EventFactory eventFactory;

    public NotificationService(EventFactory _eventFactory) {
        eventFactory = _eventFactory;
    }

    private Locale getTemplateLocale(String strLocale) {
        Locale locale = null;
        if (strLocale != null) {
            String[] arrString = null;
            if (strLocale.contains("_")) {
                arrString = strLocale.split("_");
            } else if (strLocale.contains("-")) {
                arrString = strLocale.split("-");
            }
            if (arrString != null && arrString.length == 2) {
                locale = new Locale(arrString[0], arrString[1]);
            }
        }

        if (locale == null) {
            locale = new Locale("vi", "VN");
        }

        return locale;
    }

    public static String replace(Map<String, Object> mapper, String temp) {
        StringBuffer buffer = new StringBuffer();
        if (temp != null && !temp.isEmpty()) {
            Matcher matcher = PATTERN_URI.matcher(temp);
            while (matcher.find()) {
                String name = matcher.group("name");
                if (mapper != null && mapper.containsKey(name)) {
                    Object value = mapper.get(name);
                    if (value == null) {
                        value = "";
                    }
                    matcher.appendReplacement(buffer, value.toString());
                } else {
                    matcher.appendReplacement(buffer, "N/A");
                }
            }
            matcher.appendTail(buffer);
        }
        return buffer.toString();
    }

    public EventRequest createNotice(Long cid, String channel, String subject, String content,
                                     Set<String> to, Map<String, Object> mapper) {
        EventRequest eventRequest = new EventRequest();
        eventRequest.setEvent(channel);
        EventCommand payload = new EventCommand();
        payload.setSubject(replace(mapper, subject));
        payload.setContent(replace(mapper, content));
        payload.setTo(to);
        payload.setCid(cid);
        eventRequest.setPayload(payload);
        return eventRequest;
    }

    public EventRequest createNotice(Long cid, String channel, String subject, String content,
                                     Map<String, List<String>> to, List<String> attachments,
                                     Map<String, Object> mapper) {
        EventRequest eventRequest = new EventRequest();
        eventRequest.setEvent(channel);
        eventRequest.setCompanyId(cid);
        EventCommand payload = new EventCommand();
        payload.setSubject(replace(mapper, subject));
        payload.setContent(replace(mapper, content));
        payload.setCid(cid);
        payload.setChannel(channel);

        for (Map.Entry<String, List<String>> item : to.entrySet()) {
            Set<String> val = new HashSet<>(item.getValue());
            if (Objects.equals(item.getKey(), TO)) {
                payload.setTo(val);
            }
            else if (Objects.equals(item.getKey(), CC)) {
                payload.setCc(val);
            }
            else if (Objects.equals(item.getKey(), BCC)) {
                payload.setBcc(val);
            }
            else if (Objects.equals(item.getKey(), EMAILS_KEY)) {
                payload.setEmails(val);
            }
            else if (Objects.equals(item.getKey(), CC_EMAILS_KEY)) {
                payload.setCc_emails(val);
            }
            else if (Objects.equals(item.getKey(), BCC_EMAILS_KEY)) {
                payload.setBcc_emails(val);
            }
        }

        if (attachments != null) payload.setAttachments(attachments);

        eventRequest.setPayload(payload);

        return eventRequest;
    }

    public void sendNotice(EventRequest message) {
        //log.info("====> send notice: " + message.toString());
        eventFactory.publishNotice(message.getCompanyId(), message);
    }
}
