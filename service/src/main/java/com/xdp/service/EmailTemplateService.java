package com.xdp.service;

import com.xdp.ebiddinglib.services.EmailService;
import com.xdp.ebiddinglib.services.dto.MailTemplateDto;
import com.xdp.ebiddinglib.utils.enums.GroupMailEnum;
import com.xdp.command.EmailTemplateCommand;
import com.xdp.dto.EmailTemplateDto;
import com.xdp.ebiddinglib.utils.enums.MailTemplateEnum;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.EmailTemplate;
import com.xdp.repository.EmailTemplateRepository;
import com.xdp.utils.constant.ValidationCode;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Log4j2
public class EmailTemplateService extends BaseService<EmailTemplate, String, EmailTemplateRepository> implements Loggable {

    private final EmailService _emailService;

    public EmailTemplateService(EmailTemplateRepository repository, EmailService emailService) {
        super(repository);
        _emailService = emailService;
    }

    @Transactional
    public EmailTemplate createEmailTemplate(Long cid, String uid, EmailTemplateCommand command) {
        command.setApplication("ebidding-service");
        MailTemplateDto config = _emailService.createMailContent(cid, uid, command);
        if (config.getId() == null) {
            throw new BusinessException(ValidationCode.cannot_create_email_content);
        } else {
            StringBuilder emailGroup = new StringBuilder();
            for (String a : command.getEmailGroup()) {
                emailGroup.append(a).append(";");
            }

            StringBuilder cc = new StringBuilder();
            if (command.getCc() != null && command.getCc().size() > 0){
                for (String a : command.getCc()) {
                    cc.append(a).append(";");
                }
            }

            EmailTemplate result = EmailTemplate.builder()
                    .templateCode(genCode())
                    .title(command.getTitle())
                    .noticeConfigId(config.getId())
                    .typeMail(command.getTypeMail())
                    .channel(command.getChannel())
                    .locale(command.getLocale())
                    .emailGroup(String.valueOf(emailGroup))
                    .cc(String.valueOf(cc))
                    .impact(command.getImpact())
                    .build();
            return repository.save(result);
        }
    }

    @Transactional
    public EmailTemplate updateEmailTemplate(Long cid, String uid, String emailTemplateId, EmailTemplateCommand command) {
        command.setApplication("ebidding-service");
        Optional<EmailTemplate> check = repository.findById(emailTemplateId);

        if (check.isEmpty()) {
            throw new BusinessException(ValidationCode.not_found);
        }

        EmailTemplate emailTemplate = check.get();

        StringBuilder emailGroup = new StringBuilder();
        for (String a : command.getEmailGroup()) {
            emailGroup.append(a).append(";");
        }

        StringBuilder cc = new StringBuilder();
        for (String a : command.getCc()) {
            cc.append(a).append(";");
        }

        command.setStatus(1);
        command.setCompanyId(cid);

        MailTemplateDto config = _emailService.updateMailContent(cid, uid, emailTemplate.getNoticeConfigId(), JsonObject.mapFrom(command));
        emailTemplate.setTitle(command.getTitle());
        emailTemplate.setTypeMail(command.getTypeMail());
        emailTemplate.setEmailGroup(String.valueOf(emailGroup));
        emailTemplate.setCc(String.valueOf(cc));
        emailTemplate.setImpact(command.getImpact());
        emailTemplate.setChannel(command.getChannel());
        emailTemplate.setLocale(command.getLocale());
        return repository.save(emailTemplate);
    }

    public EmailTemplateDto getEmailTemplate(Long cid, String uid, String emailTemplateId) {
        EmailTemplateDto result = new EmailTemplateDto();
        Optional<EmailTemplate> check = repository.findById(emailTemplateId);

        if (check.isEmpty()) {
            throw new BusinessException(ValidationCode.not_found);
        }

        EmailTemplate emailTemplate = check.get();
        result = MapperUtils.map(emailTemplate, EmailTemplateDto.class);

        MailTemplateDto config = _emailService.getTemplateById(cid, uid, emailTemplate.getNoticeConfigId());

        result.setApplication(config.getApplication());
        result.setCode(config.getCode());
        result.setLocale(config.getLocale());
        result.setAction(config.getAction());
        result.setChannel(config.getChannel());
        result.setTitle(config.getTitle());
        result.setEmailGroup(List.of(emailTemplate.getEmailGroup().split(";")));
        result.setCc(List.of(emailTemplate.getCc().split(";")));
        result.setContent(config.getContent());
        result.setStatus(emailTemplate.getStatus());

        return result;
    }

    public Page getAllEmailTemplate(Long cid, String uid,String query,Integer status, Set<String> typeMail,
                                    Set<String> channel, Set<String> locale, Set<String> emailGroup, Pageable pageable) {
        if (query == null || query.isEmpty()){
            query = null;
        }
        if (typeMail == null || typeMail.size() == 0) {
            typeMail = null;
        }
        if (channel == null || channel.size() == 0) {
            channel = null;
        }
        if (locale == null || locale.size() == 0) {
            locale = null;
        }
        if (emailGroup == null || emailGroup.size() == 0) {
            emailGroup = null;
        }

        return repository.filterAndFind(typeMail, channel, locale, emailGroup, status, query, pageable);
    }

    //@Transactional(readOnly = true)
    public List<HashMap<String, String>> defaultContentTemplate(Long companyId, String uid, String code) {
//        List<HashMap<String, String>> codes = new ArrayList<>();
        HashMap<String, String> mapcheck = new HashMap<>();

        for (Map.Entry<String, List<HashMap<String, String>>> item : MailTemplateEnum.mapGroup().entrySet()) {
            if (item.getKey().equals(code)) {
//                if (mapcheck.equals(item.getValue().get(0).get(code))){
//                    continue;
//                }
//                mapcheck = item.getValue().get(0).get(code);

                return item.getValue();
            }
        }
        return new ArrayList<>();
    }

    //@Transactional(readOnly = true)
    public List<HashMap<String, String>> defaultContentGroupMail(Long companyId, String uid, String code) {
//        List<HashMap<String, String>> codes = new ArrayList<>();
        HashMap<String, String> mapcheck = new HashMap<>();

        for (Map.Entry<String, List<HashMap<String, String>>> item : GroupMailEnum.mapGroup().entrySet()) {
            if (item.getKey().equals(code)) {
//                if (mapcheck.equals(item.getValue().get(0).get(code))){
//                    continue;
//                }
//                mapcheck = item.getValue().get(0).get(code);

                return item.getValue();
            }
        }
        return new ArrayList<>();
    }

    @Transactional
    public EmailTemplate deleteEmailTemplate(Long cid, String uid, String emailTemplateId, Integer status) {
        Optional<EmailTemplate> check = repository.findById(emailTemplateId);

        if (check.isEmpty()) {
            throw new BusinessException(ValidationCode.not_found);
        }
        EmailTemplate emailTemplate = check.get();

//        MailTemplateDto config = _emailService.deleteMailContent(cid, uid, emailTemplate.getNoticeConfigId());

        emailTemplate.setStatus(status);
        return repository.save(emailTemplate);
    }

    private String genCode() {
        List<EmailTemplate> check = repository.findByType();

        if (check.size() == 0) {
            return "TEMPLATE_000001";
        }
        String count[] = check.get(0).getTemplateCode().split("_");
        Integer number = Integer.valueOf(count[1]);

        int dem = 6;
        String format = "%0" + dem + "d";

        return "TEMPLATE_" + String.format(format, Integer.parseInt(count[1]) + 1);
    }
}
