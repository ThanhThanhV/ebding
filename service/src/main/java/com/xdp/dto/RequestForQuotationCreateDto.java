package com.xdp.dto;

import com.xdp.command.RfqItemCreateCommand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class RequestForQuotationCreateDto {
    private String actor;
    private String rfqNumber;
    private List<RfqItemCreateCommand> items;
}
