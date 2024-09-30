package com.xdp.command;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xdp.model.RequestForQuotationItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class RfqUpdateCommand implements Serializable {
    @NotBlank
    private String rfqTitle;
//    @NotNull
//    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
//    private Date quotationDeadline;
    private String generalComment;
    private String reply;

    //rfq new
    private Date quotationDeadline;
    private String rfqType;
    private String description;
    private String generalRequirement;
    private String currencyCode;
    private String state;
    private List<RequestForQuotationItem> listRequestForQuotationItemList;
}
