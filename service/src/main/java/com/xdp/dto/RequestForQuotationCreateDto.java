package com.xdp.dto;

import com.xdp.command.RfqItemCreateCommand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class RequestForQuotationCreateDto {
    private String actor;
    private String rfqNumber;
    private List<RfqItemCreateCommand> items;
}
