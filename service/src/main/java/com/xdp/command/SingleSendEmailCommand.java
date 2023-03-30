package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.Map;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class SingleSendEmailCommand implements Serializable {
    private String userId;
    private String application;
    private String code;
    private String locale;
    private Set<String> actions;
    private Set<String> channels;
    private Map<String, Object> mappers;
    private Set<String> toEmails; // list email
}
