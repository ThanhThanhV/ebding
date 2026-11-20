package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PushDocumentManagementCommand implements Serializable {
    private String correspondenceLogCode;
    private String documentName;
    private String documentTypeCode;
    private Instant sendingDate;
    private String documentNumber;
    private Instant issuingDate;
    private String type;
    private String docId;

    private PushDocumentManagementItemCommand document;
}
