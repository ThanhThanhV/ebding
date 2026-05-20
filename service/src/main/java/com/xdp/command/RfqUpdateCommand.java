package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xdp.model.RequestForQuotationItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class RfqUpdateCommand implements Serializable {
    @NotBlank
    private String rfqTitle;
//    @NotNull
//    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
//    private Instant quotationDeadline;
    private String generalComment;
    private String reply;

    //rfq new
    private Instant quotationDeadline;
    private String rfqType;
    private String description;
    private String generalRequirement;
    private String currencyCode;
    private String state;
    private List<RequestForQuotationItem> listRequestForQuotationItemList;
}
