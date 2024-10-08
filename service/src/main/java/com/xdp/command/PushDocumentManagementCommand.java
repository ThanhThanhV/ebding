package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PushDocumentManagementCommand implements Serializable {
    private String correspondenceLogCode;
    private String documentName;
    private String documentTypeCode;
    private Date sendingDate;
    private String type;
    private String docId;

    private PushDocumentManagementItemCommand document;
}
