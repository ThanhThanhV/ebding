package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class SingleEventSentByTemplateCommand implements Serializable {
    private String userId;
    private String application;
    private String code;
    private String locale;
    private Set<String> actions;
    private String title; // nếu trường này có, thì sẽ gửi theo trường content, ko thì theo template (locale, code, action))
    private String content; // nếu trường này có, thì sẽ gửi theo trường content, ko thì theo template (locale, code, action))
    private Set<String> channels;
    private Map<String, Object> mappers;
//    private Set<String> toUserIds;
    private Map<String, List<String>> to; // danh sách gồm userId, email: to, cc, bcc, emails, cc_emails, bcc_emails
    private List<String> attachments;
}
