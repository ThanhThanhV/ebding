package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
//@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseOrderDocumentDTO {

    private String attachmentId;
    private String attachmentName;
    private String attachmentState;
    private String attachmentType;
}
