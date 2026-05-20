package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SingleEventSentCommand implements Serializable {
    private String content;
    private String title;
    private Set<String> channels;
    private Map<String, Object> mappers;
//    private Set<String> toUserIds;
    private Map<String, List<String>> to;
    private List<String> attachments;
    private OptionalPayloadCommand optionalPayload;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Slf4j
    public static class OptionalPayloadCommand implements Serializable {
        private String args;
        private List<String> params;
        private String collapse_key;
         private String application;
        private String event;
    }
}
