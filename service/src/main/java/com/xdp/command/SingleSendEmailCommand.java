package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.Map;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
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
