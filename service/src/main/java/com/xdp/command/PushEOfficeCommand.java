package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PushEOfficeCommand implements Serializable {
    @NotBlank
    private String transactionId;
    private String serial;
    private String requester;
    @NotBlank
    private String type; //EP_123, 456
    private String requestType; //--> RequestHistoryTypeEnum
    private String title;
    private String content;
    @JsonProperty("extends")
    private List<HashMap<String, String>> additions;
    @NotBlank
    private List<PushEOfficeItemCommand> files;
}
