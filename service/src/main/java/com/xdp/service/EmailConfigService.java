package com.xdp.service;

import com.esotericsoftware.minlog.Log;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.xdp.ebidding.handler.HandleJson;
import com.xdp.ebiddinglib.command.MailTemplateCommand;
import com.xdp.ebiddinglib.command.SendEmailCommand;
import com.xdp.ebiddinglib.services.EmailService;
import com.xdp.ebiddinglib.services.NotificationService;
import com.xdp.command.EmailConfigCreateCommand;
import com.xdp.command.EmailSendCommand;
import com.xdp.ebiddinglib.services.dto.MailTemplateDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.EmailConfig;
import com.xdp.repository.EmailConfigRepository;
import com.xdp.utils.constant.BusinessCode;
import com.xdp.utils.enums.BiddingPackageEnum;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class EmailConfigService extends BaseService<EmailConfig, String, EmailConfigRepository> implements Loggable {

    private HandleJson handleJson;

    private final ObjectMapper mapper;

    private final RequestForQuotationService requestForQuotationService;
    private final BiddingPackageService biddingPackageService;
    private final EmailService _emailService;

    @Value("${nspace.service.storage.PREVIEW_URL:https://api.xdp.vn/xdp/storage}")
    public String storagePreviewPublicUrl;

    public EmailConfigService(EmailConfigRepository repository, ObjectMapper mapper, RequestForQuotationService requestForQuotationService, BiddingPackageService biddingPackageService, EmailService emailService) {
        super(repository);
        this.mapper = mapper;
        this.requestForQuotationService = requestForQuotationService;
        this.biddingPackageService = biddingPackageService;
        _emailService = emailService;
    }

    public EmailConfig creatEmailConfig(EmailConfigCreateCommand command) {
        StringBuilder states = new StringBuilder();
        Optional<EmailConfig> stateOptional = repository.findByRefIdAndRefTypeAndType(command.getRefId(), command.getRefType(), command.getType());

        if (stateOptional.isPresent()) {
            throw new BusinessException(BusinessCode.state_is_existed);
        }

        for (String i : command.getProps()) {
            states.append(i).append(";");
        }

        EmailConfig emailConfig = new EmailConfig();
        emailConfig.setType(command.getType());
        emailConfig.setRefId(command.getRefId());
        emailConfig.setRefType(command.getRefType());
        emailConfig.setProps(String.valueOf(states));

        return repository.save(emailConfig);
    }

    public EmailConfig updateNextState(EmailConfigCreateCommand command) {
        StringBuilder states = new StringBuilder();
        Optional<EmailConfig> emailConfigOptional = repository.findByRefIdAndRefTypeAndType(command.getRefId(), command.getRefType(), command.getType());

        if (emailConfigOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.state_is_existed);
        }
        for (String i : command.getProps()) {
            states.append(i).append(",");
        }

        EmailConfig emailConfig = emailConfigOptional.get();

        emailConfig.setRefId(command.getRefId());
        emailConfig.setRefType(command.getRefType());
        String json;
        try {
            ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
            json = ow.writeValueAsString(command.getConfig());
        } catch (JsonProcessingException ex) {
            Log.error("request error");
            throw new BusinessException(BusinessCode.request_error);
        }
        emailConfig.setProps(json);

        return repository.save(emailConfig);
    }

    public Object getALlProps(String refId, String refType, String type) {
        Optional<EmailConfig> emailConfigOptional = repository.findByRefIdAndRefTypeAndType(refId, refType, type);

        if (emailConfigOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.state_is_existed);
        }

        JsonNode rootNode = null;
        try {
            rootNode = mapper.readTree(emailConfigOptional.get().getProps());
        } catch (JsonProcessingException ex) {
            System.out.println(ex.getMessage());
        }
        return rootNode;
    }

    public List<String> getPropsById(String refId, String refType, String type) {
        Optional<EmailConfig> emailConfigOptional = repository.findByRefIdAndRefTypeAndType(refId, refType,type);

        if (emailConfigOptional.isEmpty()) {
            throw new BusinessException(BusinessCode.state_is_existed);
        }

        return List.of(emailConfigOptional.get().getProps().split(";"));
    }

    public String fillDataIntoTemplate(String refId, String refType, Object object, String templateNotFill) {

        Map<String, Object> input = new HashMap<>();

        for (Field field : object.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                input.put(field.getName(), field.get(object));
            } catch (Exception e) {
            }
        }

        Map<String, Object> map = new HashMap<>();
        List<String> props = getPropsById(refId, refType, "TEMPLATE");

        for (String prop : props) {
            map.put(prop, input.get(prop));
        }

        return NotificationService.replace(map, templateNotFill);
    }

    public List<String> getUser(String refId, String refType) {
        return getPropsById(refId, refType, "USER");
    }

    public HttpStatus preSend(Long companyId, String actor, String refUser, String refTemplate, EmailSendCommand cmd, Object object) {
        if (cmd.getRfqNumber() != null) {
            requestForQuotationService.updateStateAfterSendRFQ(companyId, actor, cmd.getRfqNumber());
        }

//        update state of bidding package is invitation bidding
        if (!StringUtils.isEmpty(cmd.getBiddingPackageCode())) {
            biddingPackageService.changeState(companyId, null, cmd.getBiddingPackageCode(),
                    BiddingPackageEnum.INVITATION_BIDDING.getValue(), null);
        }

        // return url download/preview file
        String content = cmd.getContent();

        content = fillDataIntoTemplate(refTemplate, refTemplate, object, content);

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
        List<String> listTo = new ArrayList<>(userTo);
//        listTo.addAll(getUser(refUser, refUser));
        listTo.remove("null");

        //        TODO resolve send mail in separate thread
        SendEmailCommand command = SendEmailCommand.builder()
                .attachments(cmd.getAttachments())
                .bcc(new HashSet<>())
                .cc(new HashSet<>())
                .to(new HashSet<>(listTo))
                .content(content)
                .from(cmd.getFrom())
                .fromName(cmd.getFromName())
                .subject(cmd.getSubject())
                .build();

        return _emailService.send(command);
    }

    public MailTemplateDto getMailContent(Long cid, MailTemplateCommand cmd){
        cmd.setCompanyId(cid);
        cmd.setApplication("ebidding-service-test");
        cmd.setChannel("email");
        return _emailService.getMailContentByTemplate(cmd);
    }

//    public List<String> nextState(String currentState, String state){
//        Optional<State> stateOptional = repository.findByCurrentState(currentState);
//
//        if (stateOptional.isEmpty()){
//            throw new BusinessException(BusinessCode.state_is_existed);
//        }
//        if (!checkNextState(currentState, state)){
//            throw new BusinessException(BusinessCode.state_is_existed);
//        }
//        Optional<State> nextStateOptional = repository.findByCurrentState(state);
//        List<String> nextState = List.of(nextStateOptional.get().getNextState().split(","));
//        return nextState;
//    }

}
