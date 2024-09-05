package com.xdp.command;

import com.xdp.ebiddinglib.command.SendEmailCommand;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class RawEmailSendCommand extends SendEmailCommand {
    private Set<String> to;
    private Set<String> cc = new HashSet<String>();
    private Set<String> bcc = new HashSet<String>();
    private Set<String> attachmentId = new HashSet<String>();
    private Map<String, Object> mapper = new HashMap<>();

    private String code;
    private String biddingCode;
    private String locale;
    private Set<String> actions;
    private String title; // nếu trường này có, thì sẽ gửi theo trường content, ko thì theo template (locale, code, action))
    private String content; // nếu trường này có, thì sẽ gửi theo trường content, ko thì theo template (locale, code, action))
    private Set<String> channels;
}
