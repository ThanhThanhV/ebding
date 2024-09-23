package com.xdp.command;

import com.xdp.model.RequestForQuotationItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.Valid;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class RequestOfQuotationCreateCommand implements Serializable {
    @Valid
    private RfqCreateCommand rfqCreateCommand;
    @Valid
//    private List<RfqItemCreateCommand> itemCreateCommands;
    private List<RequestForQuotationItem> requestForQuotationItemList;
}
