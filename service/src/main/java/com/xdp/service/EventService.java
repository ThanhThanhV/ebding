package com.xdp.service;

import com.xdp.command.EmailConfigCreateCommand;
import com.xdp.command.EventTestCommand;
import com.xdp.command.SingleEventSentByTemplateCommand;
import com.xdp.command.SingleEventSentCommand;
import com.xdp.config.share.ConfigApi;
import com.xdp.dto.FirebaseDataNotiDTO;
import com.xdp.dto.NoticeConfigTemplateDto;
import com.xdp.ebiddinglib.command.EventCommand;
import com.xdp.ebiddinglib.services.EmailService;
import com.xdp.ebiddinglib.services.NotificationService;
import com.xdp.event.AddMapperToTemplateEvent;
import com.xdp.extern.NoticeConfigService;
import com.xdp.kafka.dto.EventRequest;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.user.share.UserService;
import com.xdp.utils.constant.Constants;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import java.net.URI;
import java.util.*;
import java.util.regex.Matcher;

import static com.xdp.lib.utils.Constants.PATTERN_URI;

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

    @Value("${nspace.service.notice.URL}")
    public String noticeURL;
    @Value("${nspace.service.notice.key}")
    public String noticeKey;
    @Value("${nspace.service.notice.token}")
    public String token;

    @Value("${nspace.service.notice.googleAPI}")
    public String googleAPI;
    @Value("${nspace.service.notice.googleAuthen}")
    public String googleAuthen;

    private final UserService userService;

    private final ConfigApi configApi;

    @PostConstruct
    public void init() {
        JsonObject receiveMails = new JsonObject(this.receiveMails);
        if (receiveMails.containsKey("monitor")) {
            monitorEmails = Arrays.asList(receiveMails.getString("monitor").split(","));
        }

        JsonObject headers = new JsonObject(this.eventHeader);
        eventSupperUserId = headers.getString("uid");
    }

    public EventService(NotificationService _notificationService, EmailService emailService, NoticeConfigService noticeConfigService, ApplicationEventPublisher applicationEventPublisher, UserService userService, ConfigApi configApi) {
        this.notificationService = _notificationService;
        this.emailService = emailService;
        this.noticeConfigService = noticeConfigService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.userService = userService;
        this.configApi = configApi;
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
            if (Objects.equals(item.getKey(), Constants.TO)) {
                payload.setTo(val);
            }
            else if (Objects.equals(item.getKey(), Constants.CC)) {
                payload.setCc(val);
            }
            else if (Objects.equals(item.getKey(), Constants.BCC)) {
                payload.setBcc(val);
            }
            else if (Objects.equals(item.getKey(), Constants.EMAILS_KEY)) {
                payload.setEmails(val);
            }
            else if (Objects.equals(item.getKey(), Constants.CC_EMAILS_KEY)) {
                payload.setCc_emails(val);
            }
            else if (Objects.equals(item.getKey(), Constants.BCC_EMAILS_KEY)) {
                payload.setBcc_emails(val);
            }
        }

        if (attachments != null) payload.setAttachments(attachments);

        eventRequest.setPayload(payload);

        return eventRequest;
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

            if (channel.equals(Constants.EMAIL)) {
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
            }
            else {
                for(Map.Entry<String, List<String>> toUsers : command.getTo().entrySet()) {
                    List<String> newTos = toUsers.getValue();
                    if (to.containsKey(Constants.TO)) {
                        newTos.addAll(to.get(Constants.TO));
                    }
                    to.put(Constants.TO, toUsers.getValue());
                }
            }

            // get name of package if it has not yet
            if (command.getMappers().containsKey("biddingPackageCode") && !command.getMappers().containsKey("biddingPackageName")) {
                String biddingPackageName = StaticContextAccessor.getBean(BiddingPackageService.class)
                        .getBiddingPackageNameByCode(companyId, (String) command.getMappers().get("biddingPackageCode"));
                command.getMappers().put("biddingPackageName", biddingPackageName);
            }

            EventRequest event = createNotice(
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
                            if (tpl.getAction() == null) return;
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

            } else { // send by content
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

    public void publishFireBaseNotice(String requestUserId, long companyId, String title, String content, Set<String> toUserIds, FirebaseDataNotiDTO dataNoti) {
        try {
            URI uri = new URI(noticeURL + "/publish/notice");
            HttpMethod method = HttpMethod.POST;
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = createHeader(requestUserId, companyId);
            Map<String, Object> cmd = new HashMap<>();
            Map<String, Object> payload = new HashMap<>();
            payload.put("cid", companyId);
            payload.put("subject", title);
            payload.put("content", content);

            if (dataNoti != null) {
                payload.put("collapse_key", dataNoti.getCollapseKey());
                payload.put("event", dataNoti.getEvent());
                payload.put("args", dataNoti.getArgs());
                payload.put("application", dataNoti.getApplication());
                payload.put("params", dataNoti.getParams());

            }
            payload.put("to", toUserIds);
            cmd.put("channel", "firebase");

            cmd.put("payload", payload);

            HttpEntity request = new HttpEntity<>(cmd, headers);
            ParameterizedTypeReference<BaseResponse<Object>> responeType = new ParameterizedTypeReference<BaseResponse<Object>>() {
            };
            ResponseEntity response = restTemplate.exchange(uri, method, request, responeType);
            var result = "ok";
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void publishFireBaseNoticeMock(String requestUserId, long companyId, String title, String content, Set<String> toUserIds, FirebaseDataNotiDTO dataNoti) {
        try {
            URI uri = new URI(googleAPI);
            HttpMethod method = HttpMethod.POST;
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = createHeader(requestUserId, companyId);
            headers.set("Authorization", googleAuthen);
            Map<String, Object> notification = new HashMap<>();
            Map<String, Object> data = new HashMap<>();
            Map<String, Object> payload = new HashMap<>();

            //notification
            notification.put("body", content);
            notification.put("title", title);

            //data
            data.put("event", dataNoti.getEvent());
            data.put("args", dataNoti.getArgs());
            data.put("params", dataNoti.getParams());

            //payload
            payload.put("to", token);
            payload.put("collapse_key", dataNoti.getCollapseKey());
            payload.put("notification", notification);
            payload.put("data", data);

            HttpEntity request = new HttpEntity<>(payload, headers);
            ParameterizedTypeReference<BaseResponse<Object>> responeType = new ParameterizedTypeReference<BaseResponse<Object>>() {
            };
            ResponseEntity response = restTemplate.exchange(uri, method, request, responeType);
            var result = "ok";
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    protected HttpHeaders createHeader(String userId, Long companyId) {
        final HttpHeaders headers = new HttpHeaders();
        headers.set("uid", userId);
        headers.set("cid", String.valueOf(companyId));
        headers.set("key", noticeKey);
        return headers;
    }

    public void prepareNotice(Long cid, String uid, FirebaseDataNotiDTO dataNoti, Map<String, Object> map) {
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

            var template = (JsonObject) mobileNotice.get(locale + ".firebase");

            var title = template.getString("title");
            var content = NotificationService.replace(map, template.getString("content"));

            Set<String> toUserIds = new HashSet<String>();

            toUserIds.add(uid);
            //push notice
            publishFireBaseNotice(uid, cid, title, content, toUserIds, dataNoti);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
    }
}
