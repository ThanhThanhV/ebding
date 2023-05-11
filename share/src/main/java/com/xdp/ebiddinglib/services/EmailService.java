package com.xdp.ebiddinglib.services;

import com.xdp.ebiddinglib.command.MailTemplateCommand;
import com.xdp.ebiddinglib.command.SendEmailCommand;
import com.xdp.ebiddinglib.services.dto.MailTemplateDto;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.exceptions.BusinessException;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.net.URI;
import java.util.Date;
import java.util.List;
import java.util.Properties;

@Service
@Log4j2
public class EmailService {
    @Value("${nspace.service.config.URL:nothing}")
    public String ConfigURL;
    @Value("${nspace.service.config.key:nothing}")
    public String ConfigKey;
    @Value("${nspace.businessEmail.user:'ndu6_plugon@ngs.com.vn'}")
    protected String mailUser;
    @Value("${nspace.businessEmail.password:'Cutit@1234567'}")
    protected String mailPassword;
    @Value("${nspace.businessEmail.host:'smtp.office365.com'}")
    protected String mailHost;
    @Value("${nspace.businessEmail.from:nothing}")
    protected String mailFrom;
    @Value("${nspace.businessEmail.tls: true}")
    protected Boolean mailTls;
    @Value("${nspace.businessEmail.port:'587'}")
    protected String mailPort;

    public HttpStatus send(SendEmailCommand cmd) {
        String toEmail = String.join(",", cmd.getTo());
        String ccEmail = String.join(",", cmd.getCc());
        String bccEmail = String.join(",", cmd.getBcc());

        try {
            Properties mailProps = new Properties();
//            mailProps.put("mail.smtp.from", mailFrom);
//            if (cmd.getFrom() != null) {
//                mailProps.put("mail.smtp.from", cmd.getFrom());
//            }
            mailProps.put("mail.smtp.host", mailHost);
            mailProps.put("mail.smtp.port", mailPort);
            mailProps.put("mail.smtp.auth", true);
            mailProps.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            mailProps.put("mail.smtp.ssl.trust", mailHost);
            mailProps.put("mail.smtp.ssl.protocols", "TLSv1.2");
            mailProps.put("mail.smtp.starttls.enable", "true");
            mailProps.put("mail.smtp.starttls.required", "true");

            // get session
            // Session session = Session.getDefaultInstance(props, new javax.mail.Authenticator() {
            Session session = Session.getInstance(mailProps, new javax.mail.Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(mailUser, mailPassword);
                }
            });
            MimeMessage msg = new MimeMessage(session);
            msg.addHeader("Content-type", "text/HTML; charset=UTF-8");
            msg.addHeader("format", "flowed");
            msg.addHeader("Content-Transfer-Encoding", "8bit");

            msg.setFrom(new InternetAddress(mailUser, cmd.getFromName()));
//            msg.setReplyTo(InternetAddress.parse("no_reply@example.com", false));
            msg.setSubject(cmd.getSubject(), "UTF-8");

            msg.setSentDate(new Date());

            if (!toEmail.equals("")) {
                msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail, false));
            }

            if (!ccEmail.equals("")) {
                msg.setRecipients(Message.RecipientType.CC, InternetAddress.parse(ccEmail, false));
            }

            if (!bccEmail.equals("")) {
                msg.setRecipients(Message.RecipientType.BCC, InternetAddress.parse(bccEmail, false));
            }

            // content
            // Create the message body part
            BodyPart messageBodyPart = new MimeBodyPart();
            Multipart multipart = new MimeMultipart();

            // set content text
            messageBodyPart.setContent(cmd.getContent(), "text/html; charset=utf-8");
            multipart.addBodyPart(messageBodyPart);

            // set attachment
            if (cmd.getAttachments().size() > 0) {
                // MimeBodyPart attachment = new MimeBodyPart();
                // String filename = "data/myfile.txt";
                // DataSource source = new FileDataSource(filename);
                // attachment.setDataHandler(new DataHandler(source));
                // attachment.setFileName(filename);
                // multipart.addBodyPart(attachment);
            }

            msg.setContent(multipart);

            Transport.send(msg);

        } catch (Exception ex) {
            log.error(ex);
            throw new BusinessException(ex.getMessage());
        }

        return HttpStatus.OK;
    }

    protected HttpHeaders getRequest(String requestUserId, long companyId) {
        final HttpHeaders headers = new HttpHeaders();
        headers.set("key", ConfigKey);
        headers.set("uid", requestUserId);
        headers.set("cid", String.valueOf(companyId));
        headers.set("Content-Type", "application/json;charset=UTF-8");
        return headers;
    }

    /**
     * get Template
     *
     * @param userId
     * @param companyId
     * @param channel
     * @param action
     * @param code
     * @return
     */
    public MailTemplateDto getTemplate(String userId, long companyId, String channel, String action, String code, String application) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = getRequest(userId, companyId);
        HttpEntity<ResponseEntity> request = new HttpEntity<>(headers);
        String uri = ConfigURL + "/notice-config/byCodeAction?code=" + code +
                "&action=" + action + "&application=" + application + "&channel=" + channel;

        ParameterizedTypeReference<BaseResponse<List<MailTemplateDto>>> responseType = new ParameterizedTypeReference<BaseResponse<List<MailTemplateDto>>>() {
        };

        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.GET, request, responseType);
            BaseResponse<List<MailTemplateDto>> response = (BaseResponse<List<MailTemplateDto>>) res.getBody();
            if (response.getData().size() > 0) {
                return (MailTemplateDto) response.getData().get(0);
            }
            throw new RuntimeException("template not found");
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public MailTemplateDto getTemplateById(Long companyId, String userId, String id) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = getRequest(userId, companyId);
        HttpEntity<ResponseEntity> request = new HttpEntity<>(headers);
        String uri = ConfigURL + "/notice-config/" + id;

        ParameterizedTypeReference<BaseResponse<MailTemplateDto>> responseType = new ParameterizedTypeReference<BaseResponse<MailTemplateDto>>() {
        };

        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.GET, request, responseType);
            BaseResponse<MailTemplateDto> response = (BaseResponse<MailTemplateDto>) res.getBody();
            return (MailTemplateDto) response.getData();
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public MailTemplateDto getAllTemplateBy(Long companyId, String userId, String id) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = getRequest(userId, companyId);
        HttpEntity<ResponseEntity> request = new HttpEntity<>(headers);
        String uri = ConfigURL + "/notice-config/" + id;

        ParameterizedTypeReference<BaseResponse<List<MailTemplateDto>>> responseType = new ParameterizedTypeReference<BaseResponse<List<MailTemplateDto>>>() {
        };

        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.GET, request, responseType);
            BaseResponse<List<MailTemplateDto>> response = (BaseResponse<List<MailTemplateDto>>) res.getBody();
            if (response.getData().size() > 0) {
                return (MailTemplateDto) response.getData().get(0);
            }
            throw new RuntimeException("template not found");
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Transactional
    public MailTemplateDto createMailContent(Long companyId, String userId, Object payload) {

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = getRequest(userId, companyId);
        HttpEntity request = new HttpEntity<>(payload, headers);

        String uri = ConfigURL + "/notice-config";
        ParameterizedTypeReference<BaseResponse<MailTemplateDto>> responseType = new ParameterizedTypeReference<BaseResponse<MailTemplateDto>>() {
        };
        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.POST, request, responseType);
            BaseResponse<MailTemplateDto> response = (BaseResponse<MailTemplateDto>) res.getBody();
            if (!response.getCode().equals("0")) {
                throw new BusinessException(response.getCode(), "request error");
            }
            return (MailTemplateDto) response.getData();
        } catch (Exception e) {
            log.error(e.getMessage());
            if (e.getMessage().contains("400")){
                throw new BusinessException("400", "email_template_is_exist");
            }
            throw new BusinessException("500", e.getMessage());
        }
    }

    @Transactional
    public MailTemplateDto updateMailContent(Long companyId, String userId, String id, Object payload) {

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = getRequest(userId, companyId);
        HttpEntity request = new HttpEntity<>(payload, headers);

        String uri = ConfigURL + "/notice-config/" + id;
        ParameterizedTypeReference<BaseResponse<MailTemplateDto>> responseType = new ParameterizedTypeReference<BaseResponse<MailTemplateDto>>() {
        };
        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.PUT, request, responseType);
            BaseResponse<MailTemplateDto> response = (BaseResponse<MailTemplateDto>) res.getBody();
            if (!(res.getStatusCode() == HttpStatus.OK)) {
                throw new BusinessException(response.getCode(), "request error");
            }
            return new MailTemplateDto();
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new BusinessException("500", e.getMessage());
        }
    }

    @Transactional
    public MailTemplateDto deleteMailContent(Long companyId, String userId, String id) {

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = getRequest(userId, companyId);
        HttpEntity request = new HttpEntity<>(headers);

        String uri = ConfigURL + "/notice-config/" + id;
        ParameterizedTypeReference<BaseResponse<MailTemplateDto>> responseType = new ParameterizedTypeReference<BaseResponse<MailTemplateDto>>() {
        };
        try {
            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.DELETE, request, responseType);
            BaseResponse<MailTemplateDto> response = (BaseResponse<MailTemplateDto>) res.getBody();
            if (!(res.getStatusCode() == HttpStatus.OK)) {
                throw new BusinessException(response.getCode(), "request error");
            }
            return new MailTemplateDto();
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new BusinessException("500", e.getMessage());
        }
    }

    public MailTemplateDto getMailContentByTemplate(MailTemplateCommand cmd) {
        MailTemplateDto tpl = getTemplate(cmd.getUserId(),
                cmd.getCompanyId(),
                cmd.getChannel(),
                cmd.getAction(),
                cmd.getCode(),
                cmd.getApplication());
        return tpl;
    }

    /**
     * create template
     * @return
     */
//    public Boolean createTemplate(CreateTemplateDto) {
//        RestTemplate restTemplate = new RestTemplate();
//        HttpHeaders headers = getRequest(userId, companyId);
//        HttpEntity<ResponseEntity> request = new HttpEntity<>(headers);
//        String uri = ConfigURL + "/notice-config/byCodeAction?code=" + code +
//                "&action=" + action + "&application=" + application + "&channel=" + channel;
//
//        ParameterizedTypeReference<BaseResponse<MailTemplateDto>> responseType = new ParameterizedTypeReference<BaseResponse<MailTemplateDto>>(){};
//        BaseResponse<MailTemplateDto> response = null;
//
//        try {
//            ResponseEntity res = restTemplate.exchange(new URI(uri), HttpMethod.GET, request, responseType);
//            response = (BaseResponse<MailTemplateDto>) res.getBody();
//            return "";
//        } catch (Exception e) {
//            throw new RuntimeException(e.getMessage());
//        }
//    }
}
